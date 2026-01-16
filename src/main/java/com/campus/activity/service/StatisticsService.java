package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class StatisticsService {
    
    private final ActivityMapper activityMapper;
    private final RegistrationMapper registrationMapper;
    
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
    
    public List<CategoryStatistics> getCategoryStatistics() {
        List<Activity> activities = activityMapper.selectList(null);
        
        Map<String, Long> categoryCount = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory, Collectors.counting()));
        
        return categoryCount.entrySet().stream()
                .map(entry -> {
                    CategoryStatistics stat = new CategoryStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(entry.getValue().intValue());
                    return stat;
                })
                .collect(Collectors.toList());
    }
    
    public List<Activity> getHotActivities(int limit) {
        return activityMapper.selectList(
            new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 2)
                .orderByDesc(Activity::getViewCount)
                .last("LIMIT " + limit)
        );
    }
    
    public List<ActivityTrend> getActivityTrend(int days) {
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
        
        List<ActivityTrend> result = new ArrayList<>();
        for (int i = 0; i < days; i++) {
            LocalDate date = startDate.plusDays(i);
            String dateStr = date.format(DateTimeFormatter.ofPattern("MM-dd"));
            ActivityTrend trend = new ActivityTrend();
            trend.setDate(dateStr);
            trend.setCount(dateCount.getOrDefault(date.format(DateTimeFormatter.ofPattern("yyyy-MM-dd")), 0L).intValue());
            result.add(trend);
        }
        
        return result;
    }
    
    public List<CategoryDetailStatistics> getCategoryDetailStatistics() {
        List<Activity> activities = activityMapper.selectList(null);
        
        Map<String, List<Activity>> categoryMap = activities.stream()
                .collect(Collectors.groupingBy(Activity::getCategory));
        
        return categoryMap.entrySet().stream()
                .map(entry -> {
                    CategoryDetailStatistics stat = new CategoryDetailStatistics();
                    stat.setCategory(entry.getKey());
                    stat.setCount(entry.getValue().size());
                    stat.setViewCount(entry.getValue().stream().mapToInt(Activity::getViewCount).sum());
                    stat.setLikeCount(entry.getValue().stream().mapToInt(Activity::getLikeCount).sum());
                    stat.setParticipantCount(entry.getValue().stream().mapToInt(Activity::getCurrentParticipants).sum());
                    return stat;
                })
                .collect(Collectors.toList());
    }
    
    public List<ActivityScatter> getActivityScatterData() {
        List<Activity> activities = activityMapper.selectList(
            new LambdaQueryWrapper<Activity>()
                .eq(Activity::getStatus, 2)
        );
        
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
    
    public List<StatusStatistics> getStatusStatistics() {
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
                    StatusStatistics stat = new StatusStatistics();
                    stat.setStatus(entry.getKey());
                    stat.setStatusName(statusNames.getOrDefault(entry.getKey(), "未知"));
                    stat.setCount(entry.getValue().intValue());
                    return stat;
                })
                .sorted(Comparator.comparingInt(StatusStatistics::getStatus))
                .collect(Collectors.toList());
    }
    
    @Data
    public static class CategoryStatistics {
        private String category;
        private Integer count;
    }
    
    @Data
    public static class ActivityTrend {
        private String date;
        private Integer count;
    }
    
    @Data
    public static class CategoryDetailStatistics {
        private String category;
        private Integer count;
        private Integer viewCount;
        private Integer likeCount;
        private Integer participantCount;
    }
    
    @Data
    public static class ActivityScatter {
        private String title;
        private Integer viewCount;
        private Integer participantCount;
        private Integer likeCount;
        private String category;
    }
    
    @Data
    public static class StatusStatistics {
        private Integer status;
        private String statusName;
        private Integer count;
    }
}
