package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.mapper.UserMapper;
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
 * 智能推荐服务
 * 基于内容的推荐算法 + 协同过滤 + 热度排序
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RecommendService {
    
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    private final RegistrationMapper registrationMapper;
    private final RedisTemplate<String, Object> redisTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();
    
    // 推荐算法权重配置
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
     * 获取推荐活动列表
     * 使用混合推荐策略：基于内容 + 协同过滤 + 热度 + 时间衰减
     */
    public List<Activity> getRecommendedActivities(Long userId, int limit) {
        // 尝试从缓存获取
        String cacheKey = "recommend:user:" + userId;
        List<Activity> cachedResult = (List<Activity>) redisTemplate.opsForValue().get(cacheKey);
        if (cachedResult != null && !cachedResult.isEmpty()) {
            log.info("从缓存获取推荐结果，用户ID: {}", userId);
            return cachedResult.stream().limit(limit).collect(Collectors.toList());
        }
        
        User user = userMapper.selectById(userId);
        if (user == null) {
            log.warn("用户不存在，返回热门活动，用户ID: {}", userId);
            return getHotActivities(limit);
        }
        
        // 获取用户兴趣标签
        Set<String> userInterests = parseInterestTags(user.getInterestTags());
        
        // 获取用户历史报名记录
        List<Registration> userRegistrations = registrationMapper.selectList(
            new LambdaQueryWrapper<Registration>()
                .eq(Registration::getUserId, userId)
        );
        Set<Long> registeredActivityIds = userRegistrations.stream()
                .map(Registration::getActivityId)
                .collect(Collectors.toSet());
        
        // 获取所有可推荐的活动（已发布且未结束）
        List<Activity> allActivities = activityMapper.selectList(
            new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 2)
                .ge(Activity::getEndTime, LocalDateTime.now())
                .orderByDesc(Activity::getCreateTime)
        );
        
        if (allActivities.isEmpty()) {
            log.info("没有可推荐的活动");
            return Collections.emptyList();
        }
        
        // 计算推荐分数
        Map<Activity, Double> scoreMap = new HashMap<>();
        Map<String, Integer> categoryCount = new HashMap<>();
        
        for (Activity activity : allActivities) {
            // 跳过已报名的活动
            if (registeredActivityIds.contains(activity.getId())) {
                continue;
            }
            
            // 跳过已满员的活动
            if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
                continue;
            }
            
            double score = calculateRecommendScore(activity, user, userInterests, registeredActivityIds);
            scoreMap.put(activity, score);
            
            // 统计分类分布
            categoryCount.merge(activity.getCategory(), 1, Integer::sum);
        }
        
        // 应用多样性调整
        scoreMap = applyDiversityBoost(scoreMap, categoryCount);
        
        // 排序并返回结果
        List<Activity> recommendedActivities = scoreMap.entrySet().stream()
                .sorted(Map.Entry.<Activity, Double>comparingByValue().reversed())
                .limit(limit * 2) // 多取一些用于后续过滤
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 缓存结果（5分钟）
        if (!recommendedActivities.isEmpty()) {
            redisTemplate.opsForValue().set(cacheKey, recommendedActivities, 5, TimeUnit.MINUTES);
        }
        
        log.info("为用户 {} 生成推荐列表，共 {} 个活动", userId, recommendedActivities.size());
        return recommendedActivities.stream().limit(limit).collect(Collectors.toList());
    }
    
    /**
     * 计算推荐分数（综合评分）
     */
    private double calculateRecommendScore(Activity activity, User user, 
                                          Set<String> userInterests, 
                                          Set<Long> registeredActivityIds) {
        double score = 0.0;
        
        // 1. 基于内容的推荐分数
        score += calculateContentBasedScore(activity, userInterests);
        
        // 2. 热度分数
        score += calculatePopularityScore(activity);
        
        // 3. 时间衰减分数
        score += calculateTimeDecayScore(activity);
        
        // 4. 协同过滤分数
        score += calculateCollaborativeScore(activity, registeredActivityIds);
        
        // 5. 报名率分数
        score += calculateRegistrationRateScore(activity);
        
        return score;
    }
    
    /**
     * 基于内容的推荐分数
     */
    private double calculateContentBasedScore(Activity activity, Set<String> userInterests) {
        double score = 0.0;
        
        if (userInterests.isEmpty()) {
            return score;
        }
        
        Set<String> activityTags = parseInterestTags(activity.getTags());
        
        // 精确匹配兴趣标签
        for (String interest : userInterests) {
            if (activityTags.contains(interest)) {
                score += WEIGHT_INTEREST_MATCH;
            }
            
            // 分类匹配
            if (activity.getCategory() != null && activity.getCategory().equals(interest)) {
                score += WEIGHT_CATEGORY_MATCH;
            }
            
            // 模糊匹配（标题或描述包含兴趣关键词）
            if (activity.getTitle() != null && activity.getTitle().contains(interest)) {
                score += WEIGHT_TAG_MATCH;
            }
        }
        
        // 标签匹配度加成
        long matchCount = activityTags.stream()
                .filter(userInterests::contains)
                .count();
        if (matchCount > 0) {
            score += matchCount * WEIGHT_TAG_MATCH;
        }
        
        return score;
    }
    
    /**
     * 热度分数（浏览量、点赞数、参与人数）
     */
    private double calculatePopularityScore(Activity activity) {
        double score = 0.0;
        
        score += activity.getViewCount() * WEIGHT_VIEW_COUNT;
        score += activity.getLikeCount() * WEIGHT_LIKE_COUNT;
        score += activity.getCurrentParticipants() * WEIGHT_PARTICIPANT;
        
        return score;
    }
    
    /**
     * 时间衰减分数（越接近开始时间，分数越高）
     */
    private double calculateTimeDecayScore(Activity activity) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startTime = activity.getStartTime();
        
        if (startTime == null || startTime.isBefore(now)) {
            return 0.0;
        }
        
        // 计算距离开始时间的天数
        long daysUntilStart = ChronoUnit.DAYS.between(now, startTime);
        
        // 时间衰减函数：1-7天内的活动得分最高
        if (daysUntilStart <= 7) {
            return WEIGHT_TIME_DECAY * (8 - daysUntilStart);
        } else if (daysUntilStart <= 14) {
            return WEIGHT_TIME_DECAY * 0.5;
        } else if (daysUntilStart <= 30) {
            return WEIGHT_TIME_DECAY * 0.2;
        }
        
        return 0.0;
    }
    
    /**
     * 协同过滤分数（基于用户行为的相似度）
     */
    private double calculateCollaborativeScore(Activity activity, Set<Long> userRegisteredIds) {
        if (userRegisteredIds.isEmpty()) {
            return 0.0;
        }
        
        // 查找报名了相似活动的其他用户
        List<Registration> similarRegistrations = registrationMapper.selectList(
            new LambdaQueryWrapper<Registration>()
                .in(Registration::getActivityId, userRegisteredIds)
                .ne(Registration::getActivityId, activity.getId())
        );
        
        // 统计这些用户还报名了哪些活动
        Set<Long> similarUserIds = similarRegistrations.stream()
                .map(Registration::getUserId)
                .collect(Collectors.toSet());
        
        if (similarUserIds.isEmpty()) {
            return 0.0;
        }
        
        // 查看这些相似用户是否报名了当前活动
        long similarUserRegistrationCount = registrationMapper.selectCount(
            new LambdaQueryWrapper<Registration>()
                .eq(Registration::getActivityId, activity.getId())
                .in(Registration::getUserId, similarUserIds)
        );
        
        // 相似用户报名比例越高，推荐分数越高
        double ratio = (double) similarUserRegistrationCount / similarUserIds.size();
        return ratio * WEIGHT_COLLABORATIVE * 10;
    }
    
    /**
     * 报名率分数（报名人数/最大人数）
     */
    private double calculateRegistrationRateScore(Activity activity) {
        if (activity.getMaxParticipants() == 0) {
            return 0.0;
        }
        
        double rate = (double) activity.getCurrentParticipants() / activity.getMaxParticipants();
        
        // 报名率在30%-70%之间的活动得分较高（既有热度又有名额）
        if (rate >= 0.3 && rate <= 0.7) {
            return 2.0;
        } else if (rate < 0.3) {
            return 1.0;
        } else if (rate < 0.9) {
            return 0.5;
        }
        
        return 0.0;
    }
    
    /**
     * 应用多样性提升（避免推荐结果过于单一）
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
     * 解析兴趣标签JSON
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
    
    /**
     * 清除用户推荐缓存
     */
    public void clearUserRecommendCache(Long userId) {
        String cacheKey = "recommend:user:" + userId;
        redisTemplate.delete(cacheKey);
        log.info("清除用户推荐缓存，用户ID: {}", userId);
    }
}
