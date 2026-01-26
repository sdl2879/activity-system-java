package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.RecommendService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

/**
 * 智能推荐服务实现类
 * 核心逻辑：基于内容的推荐算法 + 协同过滤 + 热度排序 + 多样性调整
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendServiceImpl implements RecommendService {

    // 依赖注入
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final RegistrationMapper registrationMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // 推荐算法权重配置（常量）
    private static final double WEIGHT_INTEREST_MATCH = 5.0;      // 兴趣匹配权重
    private static final double WEIGHT_CATEGORY_MATCH = 3.0;      // 分类匹配权重
    private static final double WEIGHT_TAG_MATCH = 2.0;           // 标签匹配权重
    private static final double WEIGHT_VIEW_COUNT = 0.01;         // 浏览量权重
    private static final double WEIGHT_LIKE_COUNT = 0.05;         // 点赞数权重
    private static final double WEIGHT_PARTICIPANT = 0.03;        // 参与人数权重
    private static final double WEIGHT_TIME_DECAY = 1.0;          // 时间衰减权重
    private static final double WEIGHT_COLLABORATIVE = 2.0;       // 协同过滤权重
    private static final double WEIGHT_DIVERSITY = 0.5;           // 多样性权重

    /**
     * 核心推荐方法：获取用户个性化推荐活动
     * 流程：缓存优先 → 用户校验 → 数据准备 → 分数计算 → 多样性调整 → 缓存结果
     */
    @Override
    public List<Activity> getRecommendedActivities(Long userId, int limit) {
        // 1. 尝试从Redis缓存获取（缓存key：recommend:user:{userId}）
        String cacheKey = "recommend:user:" + userId;
        List<Activity> cachedResult = (List<Activity>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null && !cachedResult.isEmpty()) {
            log.info("从缓存获取推荐结果，用户ID: {}", userId);
            return cachedResult.stream().limit(limit).collect(Collectors.toList());
        }

        // 2. 用户校验：用户不存在则返回热门活动兜底
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，返回热门活动，用户ID: {}", userId);
            return getHotActivities(limit);
        }

        // 3. 数据准备：解析用户兴趣标签、历史报名记录
        Set<String> userInterests = parseInterestTags(user.getInterestTags()); // 解析用户兴趣标签
        List<Registration> userRegistrations = registrationMapper.selectList( // 查询用户历史报名
                new LambdaQueryWrapper<Registration>().eq(Registration::getUserId, userId)
        );
        Set<Long> registeredActivityIds = userRegistrations.stream() // 已报名活动ID集合
                .map(Registration::getActivityId).collect(Collectors.toSet());

        // 4. 查询所有可推荐活动（已发布+未结束）
        List<Activity> allActivities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2)          // 状态：已发布
                        .ge(Activity::getEndTime, LocalDateTime.now()) // 未结束
                        .orderByDesc(Activity::getCreateTime)
        );
        if (allActivities.isEmpty()) {
            log.info("没有可推荐的活动");
            return Collections.emptyList();
        }

        // 5. 计算每个活动的推荐分数（过滤已报名/满员活动）
        Map<Activity, Double> scoreMap = new HashMap<>();
        Map<String, Integer> categoryCount = new HashMap<>(); // 分类数量统计（用于多样性调整）
        for (Activity activity : allActivities) {
            // 跳过已报名/满员活动
            if (registeredActivityIds.contains(activity.getId())
                    || activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                continue;
            }
            // 计算单活动推荐分数
            double score = calculateRecommendScore(activity, user, userInterests, registeredActivityIds);
            scoreMap.put(activity, score);
            // 统计分类分布
            categoryCount.merge(activity.getCategory(), 1, Integer::sum);
        }

        // 6. 应用多样性调整（避免分类过于单一）
        scoreMap = applyDiversityBoost(scoreMap, categoryCount);

        // 7. 排序+截取结果（多取一倍用于兜底，最终返回limit条）
        List<Activity> recommendedActivities = scoreMap.entrySet().stream()
                .sorted(Map.Entry.<Activity, Double>comparingByValue().reversed())
                .limit(limit * 2)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());

        // 8. 缓存结果（5分钟过期）
        if (!recommendedActivities.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, recommendedActivities, 5, TimeUnit.MINUTES);
        }

        log.info("为用户 {} 生成推荐列表，共 {} 个活动", userId, recommendedActivities.size());
        return recommendedActivities.stream().limit(limit).collect(Collectors.toList());
    }

    /**
     * 清除用户推荐缓存
     */
    @Override
    public void clearUserRecommendCache(Long userId) {
        String cacheKey = "recommend:user:" + userId;
        redisTemplate.delete(cacheKey);
        log.info("清除用户推荐缓存，用户ID: {}", userId);
    }

    // ------------------------------ 私有核心计算方法 ------------------------------

    /**
     * 计算单活动综合推荐分数
     * 总分 = 内容匹配分 + 热度分 + 时间衰减分 + 协同过滤分 + 报名率分
     */
    private double calculateRecommendScore(Activity activity, User user,
                                           Set<String> userInterests, Set<Long> registeredActivityIds) {
        double score = 0.0;
        score += calculateContentBasedScore(activity, userInterests); // 内容匹配分
        score += calculatePopularityScore(activity); // 热度分
        score += calculateTimeDecayScore(activity); // 时间衰减分
        score += calculateCollaborativeScore(activity, registeredActivityIds); // 协同过滤分
        score += calculateRegistrationRateScore(activity); // 报名率分
        return score;
    }

    /**
     * 计算基于内容的匹配分数（兴趣/分类/标签）
     */
    private double calculateContentBasedScore(Activity activity, Set<String> userInterests) {
        if (userInterests.isEmpty()) return 0.0;

        double score = 0.0;
        Set<String> activityTags = parseInterestTags(activity.getTags()); // 解析活动标签

        // 1. 兴趣标签精确匹配
        for (String interest : userInterests) {
            if (activityTags.contains(interest)) score += WEIGHT_INTEREST_MATCH;
            // 2. 分类匹配
            if (activity.getCategory() != null && activity.getCategory().equals(interest)) {
                score += WEIGHT_CATEGORY_MATCH;
            }
            // 3. 标题/描述模糊匹配
            if (activity.getTitle() != null && activity.getTitle().contains(interest)) {
                score += WEIGHT_TAG_MATCH;
            }
        }

        // 4. 标签匹配度加成
        long matchCount = activityTags.stream().filter(userInterests::contains).count();
        if (matchCount > 0) score += matchCount * WEIGHT_TAG_MATCH;

        return score;
    }

    /**
     * 计算热度分数（浏览量+点赞数+参与人数）
     */
    private double calculatePopularityScore(Activity activity) {
        double score = 0.0;
        score += activity.getViewCount() * WEIGHT_VIEW_COUNT;       // 浏览量权重
        score += activity.getLikeCount() * WEIGHT_LIKE_COUNT;       // 点赞数权重
        score += activity.getCurrentParticipants() * WEIGHT_PARTICIPANT; // 参与人数权重
        return score;
    }

    /**
     * 计算时间衰减分数（越接近开始时间，分数越高）
     * 规则：1-7天（高）→ 8-14天（中）→ 15-30天（低）→ 超30天（0）
     */
    private double calculateTimeDecayScore(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = activity.getStartTime();
        if (startTime == null || startTime.isBefore(now)) return 0.0;

        long daysUntilStart = ChronoUnit.DAYS.between(now, startTime);
        if (daysUntilStart <= 7) return WEIGHT_TIME_DECAY * (8 - daysUntilStart);
        else if (daysUntilStart <= 14) return WEIGHT_TIME_DECAY * 0.5;
        else if (daysUntilStart <= 30) return WEIGHT_TIME_DECAY * 0.2;
        return 0.0;
    }

    /**
     * 计算协同过滤分数（基于相似用户行为）
     * 逻辑：找报名过用户历史活动的其他用户 → 统计这些用户是否报名当前活动 → 按比例计算分数
     */
    private double calculateCollaborativeScore(Activity activity, Set<Long> registeredActivityIds) {
        if (registeredActivityIds.isEmpty()) return 0.0;

        // 1. 查找报名过用户历史活动的其他用户
        List<Registration> similarRegistrations = registrationMapper.selectList(
                new LambdaQueryWrapper<Registration>()
                        .in(Registration::getActivityId, registeredActivityIds)
                        .ne(Registration::getActivityId, activity.getId())
        );
        Set<Long> similarUserIds = similarRegistrations.stream()
                .map(Registration::getUserId).collect(Collectors.toSet());
        if (similarUserIds.isEmpty()) return 0.0;

        // 2. 统计相似用户报名当前活动的数量
        long similarUserRegistrationCount = registrationMapper.selectCount(
                new LambdaQueryWrapper<Registration>()
                        .eq(Registration::getActivityId, activity.getId())
                        .in(Registration::getUserId, similarUserIds)
        );

        // 3. 按比例计算分数
        double ratio = (double) similarUserRegistrationCount / similarUserIds.size();
        return ratio * WEIGHT_COLLABORATIVE * 10;
    }

    /**
     * 计算报名率分数（平衡热度和剩余名额）
     * 规则：30%-70%（高）→ <30%（中）→ 70%-90%（低）→ ≥90%（0）
     */
    private double calculateRegistrationRateScore(Activity activity) {
        if (activity.getMaxParticipants() == 0) return 0.0;

        double rate = (double) activity.getCurrentParticipants() / activity.getMaxParticipants();
        if (rate >= 0.3 && rate <= 0.7) return 2.0;
        else if (rate < 0.3) return 1.0;
        else if (rate < 0.9) return 0.5;
        return 0.0;
    }

    /**
     * 应用多样性提升（避免推荐结果分类过于单一）
     * 逻辑：若某分类已选超半数，降低该分类后续活动分数
     */
    private Map<Activity, Double> applyDiversityBoost(Map<Activity, Double> scoreMap,
                                                      Map<String, Integer> categoryCount) {
        Map<Activity, Double> adjustedScores = new HashMap<>();
        Map<String, Integer> selectedCount = new HashMap<>();

        for (Map.Entry<Activity, Double> entry : scoreMap.entrySet()) {
            Activity activity = entry.getKey();
            Double score = entry.getValue();
            String category = activity.getCategory();

            // 如果某个分类已经被选择太多次，降低其分数
            int selected = selectedCount.getOrDefault(category, 0);
            int total = categoryCount.getOrDefault(category, 1);

            if (selected > total / 2) {
                score *= (1 - WEIGHT_DIVERSITY);
            }

            adjustedScores.put(activity, score);
            selectedCount.merge(category, 1, Integer::sum);
        }

        return adjustedScores;
    }

    /**
     * 获取热门活动（兜底策略）
     */
    private List<Activity> getHotActivities(int limit) {
        return activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2)
                        .ge(Activity::getEndTime, LocalDateTime.now())
                        .orderByDesc(Activity::getViewCount)
                        .orderByDesc(Activity::getCurrentParticipants)
                        .last("LIMIT " + limit)
        );
    }

    /**
     * 解析兴趣标签JSON字符串为Set集合
     */
    private Set<String> parseInterestTags(String tagsJson) {
        if (tagsJson == null || tagsJson.isEmpty()) {
            return Collections.emptySet();
        }
        try {
            List<String> tags = objectMapper.readValue(tagsJson, new TypeReference<List<String>>() {});
            return new HashSet<>(tags);
        } catch (Exception e) {
            log.error("解析标签失败: {}", tagsJson, e);
            return Collections.emptySet();
        }
    }
}