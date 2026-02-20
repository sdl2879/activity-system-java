package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.College;
import com.campus.activity.entity.Registration;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.CollegeMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.StatisticsService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 统计服务实现类（修复版）
 */
@Service
@RequiredArgsConstructor
public class StatisticsServiceImpl implements StatisticsService {

    private final ActivityMapper activityMapper;
    private final RegistrationMapper registrationMapper;
    private final CollegeMapper collegeMapper;
    private final UserMapper userMapper;

    // 分类标签颜色映射
    private static final Map<String, String> CATEGORY_TAG_MAP = new HashMap<>();
    static {
        CATEGORY_TAG_MAP.put("学术", "primary");
        CATEGORY_TAG_MAP.put("文体", "success");
        CATEGORY_TAG_MAP.put("志愿", "warning");
        CATEGORY_TAG_MAP.put("社团", "danger");
        CATEGORY_TAG_MAP.put("竞赛", "info");
        CATEGORY_TAG_MAP.put("讲座", "info");
    }

    @Override
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> result = new HashMap<>();
        List<Activity> allActivities = activityMapper.selectList(null);
        result.put("totalActivities", allActivities.size());

        long publishedCount = allActivities.stream()
                .filter(a -> a.getStatus() == 2)
                .count();
        result.put("publishedActivities", publishedCount);

        List<Registration> allRegistrations = registrationMapper.selectList(null);
        result.put("totalRegistrations", allRegistrations.size());

        return result;
    }

    @Override
    public List<StatisticsService.CategoryStatistics> getCategoryStatistics() {
        List<Activity> activities = activityMapper.selectList(null);
        Map<String, Long> categoryCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()));

        return categoryCount.entrySet().stream()
                .map(entry -> {
                    StatisticsService.CategoryStatistics stat = new StatisticsService.CategoryStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(Math.toIntExact(entry.getValue()));
                    stat.setTagType(CATEGORY_TAG_MAP.getOrDefault(entry.getKey(), "info"));
                    return stat;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<Activity> getHotActivities(int limit) {
        return activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2)
                        .orderByDesc(Activity::getViewCount)
                        .last("LIMIT " + limit)
        );
    }

    @Override
    public List<StatisticsService.ActivityTrend> getActivityTrend(int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .between(Activity::getCreateTime, startDate.atStartOfDay(), endDate.atTime(23, 59, 59))
                        .orderByAsc(Activity::getCreateTime)
        );

        Map<String, Long> dateCount = activities.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        List<StatisticsService.ActivityTrend> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            StatisticsService.ActivityTrend trend = new StatisticsService.ActivityTrend();
            trend.setDate(dateStr);
            trend.setCount(Math.toIntExact(dateCount.getOrDefault(
                    date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), 0L)));
            result.add(trend);
        }

        return result;
    }

    @Override
    public List<StatisticsService.CategoryDetailStatistics> getCategoryDetailStatistics() {
        List<Activity> activities = activityMapper.selectList(null);
        Map<String, List<Activity>> categoryMap = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory));

        return categoryMap.entrySet().stream()
                .map(entry -> {
                    StatisticsService.CategoryDetailStatistics stat = new StatisticsService.CategoryDetailStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(entry.getValue().size());
                    stat.setTagType(CATEGORY_TAG_MAP.getOrDefault(entry.getKey(), "info"));
                    stat.setViewCount(entry.getValue().stream().mapToInt(Activity::getViewCount).sum());
                    stat.setLikeCount(entry.getValue().stream().mapToInt(Activity::getLikeCount).sum());
                    stat.setParticipantCount(entry.getValue().stream().mapToInt(Activity::getCurrentParticipants).sum());
                    return stat;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<StatisticsService.ActivityScatter> getActivityScatterData() {
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2)
        );

        return activities.stream()
                .map(a -> {
                    StatisticsService.ActivityScatter scatter = new StatisticsService.ActivityScatter();
                    scatter.setTitle(a.getTitle());
                    scatter.setViewCount(a.getViewCount());
                    scatter.setParticipantCount(a.getCurrentParticipants());
                    scatter.setLikeCount(a.getLikeCount());
                    scatter.setCategory(a.getCategory());
                    scatter.setTagType(CATEGORY_TAG_MAP.getOrDefault(a.getCategory(), "info"));
                    return scatter;
                })
                .collect(Collectors.toList());
    }

    @Override
    public List<StatisticsService.StatusStatistics> getStatusStatistics() {
        List<Activity> activities = activityMapper.selectList(null);
        Map<Integer, Long> statusCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getStatus, Collectors.counting()));

        Map<Integer, String> statusNames = new HashMap<>();
        statusNames.put(0, "草稿");
        statusNames.put(1, "待审核");
        statusNames.put(2, "已发布");
        statusNames.put(3, "进行中");
        statusNames.put(4, "已结束");
        statusNames.put(5, "已取消");

        return statusCount.entrySet().stream()
                .map(entry -> {
                    StatisticsService.StatusStatistics stat = new StatisticsService.StatusStatistics();
                    stat.setStatus(entry.getKey());
                    stat.setStatusName(statusNames.getOrDefault(entry.getKey(), "未知"));
                    stat.setCount(Math.toIntExact(entry.getValue()));
                    return stat;
                })
                .sorted(Comparator.comparingInt(StatisticsService.StatusStatistics::getStatus))
                .collect(Collectors.toList());
    }

    /**
     * 核心修复：适配 Long 类型的 collegeId
     */
    @Override
    public List<StatisticsService.CollegeMultiStatistics> getCollegeMultiStatistics(String role, String collegeIdStr) {
        // 1. 基础查询条件：20-150人参与
        LambdaQueryWrapper<Activity> activityWrapper = new LambdaQueryWrapper<Activity>()
                .between(Activity::getCurrentParticipants, 20, 150);

        // 2. 权限过滤（collegeId 转为 Long）
        if ("COLLEGE_ADMIN".equals(role) && collegeIdStr != null && !collegeIdStr.isEmpty()) {
            try {
                Long collegeId = Long.valueOf(collegeIdStr);
                activityWrapper.eq(Activity::getCollegeId, collegeId);
            } catch (NumberFormatException e) {
                // 转换失败时使用字符串比较（兼容旧数据）
                activityWrapper.eq(Activity::getCollegeId, collegeIdStr);
            }
        }

        // 3. 查询活动并过滤空值
        List<Activity> activities = activityMapper.selectList(activityWrapper);
        activities = activities.stream()
                .filter(a -> a.getCollegeId() != null)
                .collect(Collectors.toList());

        // 4. 获取院系信息（key 为 String 类型）
        List<College> colleges = collegeMapper.selectList(null);
        Map<String, String> collegeNameMap = colleges.stream()
                .collect(Collectors.toMap(
                        college -> String.valueOf(college.getId()),
                        College::getCollegeName,
                        (k1, k2) -> k1
                ));

        // 5. 统计院系活动数（collegeId 转为 String 作为 key）
        Map<String, Long> collegeActivityCount = activities.stream()
                .collect(Collectors.groupingBy(
                        a -> String.valueOf(a.getCollegeId()),
                        Collectors.counting()
                ));

        // 6. 统计院系活动分类
        Map<String, Map<String, Long>> collegeCategoryCount = activities.stream()
                .collect(Collectors.groupingBy(
                        a -> String.valueOf(a.getCollegeId()),
                        Collectors.groupingBy(
                                Activity::getCategory,
                                Collectors.counting()
                        )
                ));

        // 7. 统计院系学生数
        LambdaQueryWrapper<User> userWrapper = new LambdaQueryWrapper<User>()
                .eq(User::getStatus, 1);

        if ("COLLEGE_ADMIN".equals(role) && collegeIdStr != null && !collegeIdStr.isEmpty()) {
            userWrapper.eq(User::getCollege, collegeIdStr);
        }

        List<User> users = userMapper.selectList(userWrapper);
        users = users.stream()
                .filter(u -> u.getCollege() != null && !u.getCollege().trim().isEmpty())
                .collect(Collectors.toList());

        Map<String, Long> collegeStudentCount = users.stream()
                .collect(Collectors.groupingBy(
                        User::getCollege,
                        Collectors.counting()
                ));

        // 8. 构造多维度数据
        List<StatisticsService.CollegeMultiStatistics> result = new ArrayList<>();
        for (String cidStr : collegeNameMap.keySet()) {
            if ("COLLEGE_ADMIN".equals(role) && !cidStr.equals(collegeIdStr)) {
                continue;
            }

            StatisticsService.CollegeMultiStatistics stat = new StatisticsService.CollegeMultiStatistics();
            stat.setCollegeId(cidStr);
            stat.setCollegeName(collegeNameMap.getOrDefault(cidStr, "未知院系"));

            long activityCountLong = collegeActivityCount.getOrDefault(cidStr, 0L);
            stat.setActivityCount(Math.toIntExact(activityCountLong));

            // ✅ 修复：直接使用 Map<String, Long>，不再拼接标签颜色
            Map<String, Long> categoryMap = collegeCategoryCount.getOrDefault(cidStr, new HashMap<>());
            stat.setActivityCategory(categoryMap);

            long studentCountLong = collegeStudentCount.getOrDefault(cidStr, 0L);
            stat.setStudentCount(Math.toIntExact(studentCountLong));

            double participationRate = studentCountLong > 0 ?
                    (double) activityCountLong / studentCountLong * 100 : 0;
            stat.setParticipationRate(Math.round(participationRate * 100) / 100.0);

            double avgActivityPerStudent = studentCountLong > 0 ?
                    (double) activityCountLong / studentCountLong : 0;
            stat.setAvgActivityPerStudent(Math.round(avgActivityPerStudent * 100) / 100.0);

            result.add(stat);
        }

        // 排序
        result.sort((a, b) -> Integer.compare(b.getActivityCount(), a.getActivityCount()));

        return result;
    }
}