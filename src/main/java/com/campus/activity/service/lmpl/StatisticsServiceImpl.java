package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.StatisticsService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 活动统计服务实现类
 * 实现StatisticsService接口定义的所有统计方法
 * @author 开发者
 * @date 2026-03-03
 */
@Service
public class StatisticsServiceImpl implements StatisticsService {

    // 注入Mapper（使用构造器注入，符合Spring最佳实践）
    private final ActivityMapper activityMapper;
    private final RegistrationMapper registrationMapper;

    public StatisticsServiceImpl(ActivityMapper activityMapper, RegistrationMapper registrationMapper) {
        this.activityMapper = activityMapper;
        this.registrationMapper = registrationMapper;
    }

    /**
     * 实现：获取活动概览统计
     */
    @Override
    public Map<String, Object> getOverviewStatistics() {
        Map<String, Object> result = new HashMap<>();

        // 1. 查询所有活动，统计总数
        List<Activity> allActivities = activityMapper.selectList(null);
        result.put("totalActivities", allActivities.size());

        // 2. 统计已发布（status=2）的活动数量
        long publishedCount = allActivities.stream()
                .filter(a -> a.getStatus() == 2)
                .count();
        result.put("publishedActivities", publishedCount);

        // 3. 查询所有报名记录，统计总数
        List<Registration> allRegistrations = registrationMapper.selectList(null);
        result.put("totalRegistrations", allRegistrations.size());

        return result;
    }

    /**
     * 实现：获取分类统计数据
     */
    @Override
    public List<CategoryStatistics> getCategoryStatistics() {
        List<Activity> activities = activityMapper.selectList(null);

        // 按分类分组，统计每组数量
        Map<String, Long> categoryCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()));

        // 转换为DTO列表
        return categoryCount.entrySet().stream()
                .map(entry -> {
                    CategoryStatistics stat = new CategoryStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(entry.getValue().intValue());
                    return stat;
                })
                .collect(Collectors.toList());
    }

    /**
     * 实现：获取热门活动列表
     */
    @Override
    public List<Activity> getHotActivities(int limit) {
        return activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2) // 已发布状态
                        .orderByDesc(Activity::getViewCount) // 按浏览量降序
                        .last("LIMIT " + limit) // 限制返回数量
        );
    }

    /**
     * 实现：获取活动创建趋势
     */
    @Override
    public List<ActivityTrend> getActivityTrend(int days) {
        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days);

        // 查询指定时间段内创建的活动
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .between(Activity::getCreateTime,
                                startDate.atStartOfDay(),  // 开始时间：起始日0点
                                endDate.atTime(23, 59, 59)) // 结束时间：结束日23:59:59
                        .orderByAsc(Activity::getCreateTime)
        );

        // 按日期分组统计数量
        Map<String, Long> dateCount = activities.stream()
                .collect(Collectors.groupingBy(
                        a -> a.getCreateTime().toLocalDate().format(DateTimeFormatter.ofPattern("yyyy-MM-dd")),
                        Collectors.counting()
                ));

        // 构建每日趋势数据（确保连续日期，无数据则为0）
        List<ActivityTrend> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            String fullDateStr = date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd"));

            ActivityTrend trend = new ActivityTrend();
            trend.setDate(dateStr);
            trend.setCount(dateCount.getOrDefault(fullDateStr, 0L).intValue());
            result.add(trend);
        }

        return result;
    }

    /**
     * 实现：获取分类详情统计
     */
    @Override
    public List<CategoryDetailStatistics> getCategoryDetailStatistics() {
        List<Activity> activities = activityMapper.selectList(null);

        // 按分类分组
        Map<String, List<Activity>> categoryMap = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory));

        // 转换为详情统计DTO
        return categoryMap.entrySet().stream()
                .map(entry -> {
                    CategoryDetailStatistics stat = new CategoryDetailStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(entry.getValue().size());
                    // 累加该分类下的所有浏览量、点赞数、参与人数
                    stat.setViewCount(entry.getValue().stream().mapToInt(Activity::getViewCount).sum());
                    stat.setLikeCount(entry.getValue().stream().mapToInt(Activity::getLikeCount).sum());
                    stat.setParticipantCount(entry.getValue().stream().mapToInt(Activity::getCurrentParticipants).sum());
                    return stat;
                })
                .collect(Collectors.toList());
    }

    /**
     * 实现：获取活动散点图数据
     */
    @Override
    public List<ActivityScatter> getActivityScatterData() {
        // 只查询已发布的活动
        List<Activity> activities = activityMapper.selectList(
                new LambdaQueryWrapper<Activity>()
                        .eq(Activity::getStatus, 2)
        );

        // 转换为散点图DTO
        return activities.stream()
                .map(a -> {
                    ActivityScatter scatter = new ActivityScatter();
                    scatter.setTitle(a.getTitle());
                    scatter.setViewCount(a.getViewCount());
                    scatter.setParticipantCount(a.getCurrentParticipants());
                    scatter.setLikeCount(a.getLikeCount());
                    scatter.setCategory(a.getCategory());
                    return scatter;
                })
                .collect(Collectors.toList());
    }

    /**
     * 实现：获取状态统计数据
     */
    @Override
    public List<StatusStatistics> getStatusStatistics() {
        List<Activity> activities = activityMapper.selectList(null);

        // 按状态分组统计数量
        Map<Integer, Long> statusCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getStatus, Collectors.counting()));

        // 状态码与名称映射
        Map<Integer, String> statusNames = new HashMap<>();
        statusNames.put(0, "草稿");
        statusNames.put(1, "待审核");
        statusNames.put(2, "已发布");
        statusNames.put(3, "进行中");
        statusNames.put(4, "已结束");
        statusNames.put(5, "已取消");

        // 转换为状态统计DTO，并按状态码排序
        return statusCount.entrySet().stream()
                .map(entry -> {
                    StatusStatistics stat = new StatusStatistics();
                    stat.setStatus(entry.getKey());
                    stat.setStatusName(statusNames.getOrDefault(entry.getKey(), "未知"));
                    stat.setCount(entry.getValue().intValue());
                    return stat;
                })
                .sorted(Comparator.comparingInt(StatusStatistics::getStatus))
                .collect(Collectors.toList());
    }
}