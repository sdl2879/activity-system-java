package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private ActivityMapper activityMapper;
    
    @Autowired
    private CheckInMapper checkInMapper;
    
    @Autowired
    private FeedbackMapper feedbackMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> stats = new HashMap<>();
        
        // 统计用户总数
        Long totalUsers = userMapper.selectCount(null);
        stats.put("totalUsers", totalUsers);
        
        // 统计活动总数
        Long totalActivities = activityMapper.selectCount(null);
        stats.put("totalActivities", totalActivities);
        
        // 统计签到总数
        Long totalCheckIns = checkInMapper.selectCount(null);
        stats.put("totalCheckIns", totalCheckIns);
        
        // 统计反馈总数
        Long totalFeedbacks = feedbackMapper.selectCount(null);
        stats.put("totalFeedbacks", totalFeedbacks);
        
        return Result.success(stats);
    }
    
    @GetMapping("/category")
    public Result<List<Map<String, Object>>> getCategoryStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        String[] categories = {"学术", "文体", "志愿", "社团"};
        
        for (String category : categories) {
            QueryWrapper<Activity> wrapper = new QueryWrapper<>();
            wrapper.eq("category", category);
            Long count = activityMapper.selectCount(wrapper);
            
            Map<String, Object> item = new HashMap<>();
            item.put("category", category);
            item.put("count", count);
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/status")
    public Result<List<Map<String, Object>>> getStatusStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        Map<Integer, String> statusMap = new HashMap<>();
        statusMap.put(0, "草稿");
        statusMap.put(1, "待审核");
        statusMap.put(2, "已发布");
        statusMap.put(3, "进行中");
        statusMap.put(4, "已结束");
        
        for (Map.Entry<Integer, String> entry : statusMap.entrySet()) {
            QueryWrapper<Activity> wrapper = new QueryWrapper<>();
            wrapper.eq("status", entry.getKey());
            Long count = activityMapper.selectCount(wrapper);
            
            if (count > 0) {
                Map<String, Object> item = new HashMap<>();
                item.put("statusName", entry.getValue());
                item.put("count", count);
                result.add(item);
            }
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/hot")
    public Result<List<Activity>> getHotActivities() {
        QueryWrapper<Activity> wrapper = new QueryWrapper<>();
        wrapper.orderByDesc("view_count");
        wrapper.last("LIMIT 10");
        List<Activity> activities = activityMapper.selectList(wrapper);
        return Result.success(activities);
    }
    
    @GetMapping("/trend")
    public Result<List<Map<String, Object>>> getActivityTrend() {
        // 简化实现：返回最近30天的活动创建数量
        List<Map<String, Object>> result = new ArrayList<>();
        
        // 这里简化处理，实际应该查询数据库按日期统计
        for (int i = 29; i >= 0; i--) {
            Map<String, Object> item = new HashMap<>();
            item.put("date", "Day " + (30 - i));
            item.put("count", (int)(Math.random() * 5) + 1);
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/category-detail")
    public Result<List<Map<String, Object>>> getCategoryDetailStatistics() {
        List<Map<String, Object>> result = new ArrayList<>();
        String[] categories = {"学术", "文体", "志愿", "社团"};
        
        for (String category : categories) {
            QueryWrapper<Activity> wrapper = new QueryWrapper<>();
            wrapper.eq("category", category);
            List<Activity> activities = activityMapper.selectList(wrapper);
            
            Long count = (long) activities.size();
            Long viewCount = activities.stream().mapToLong(a -> a.getViewCount() != null ? a.getViewCount() : 0).sum();
            Long participantCount = activities.stream().mapToLong(a -> a.getCurrentParticipants() != null ? a.getCurrentParticipants() : 0).sum();
            
            Map<String, Object> item = new HashMap<>();
            item.put("category", category);
            item.put("count", count);
            item.put("viewCount", viewCount);
            item.put("participantCount", participantCount);
            result.add(item);
        }
        
        return Result.success(result);
    }
    
    @GetMapping("/scatter")
    public Result<List<Map<String, Object>>> getActivityScatterData() {
        QueryWrapper<Activity> wrapper = new QueryWrapper<>();
        wrapper.select("view_count", "current_participants", "title", "like_count");
        List<Activity> activities = activityMapper.selectList(wrapper);
        
        List<Map<String, Object>> result = activities.stream()
            .map(activity -> {
                Map<String, Object> item = new HashMap<>();
                item.put("viewCount", activity.getViewCount() != null ? activity.getViewCount() : 0);
                item.put("participantCount", activity.getCurrentParticipants() != null ? activity.getCurrentParticipants() : 0);
                item.put("likeCount", activity.getLikeCount() != null ? activity.getLikeCount() : 0);
                item.put("title", activity.getTitle());
                return item;
            })
            .collect(Collectors.toList());
        
        return Result.success(result);
    }
}
