package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.UserBehavior;
import com.campus.activity.mapper.UserBehaviorMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserBehaviorService {
    
    private final UserBehaviorMapper userBehaviorMapper;
    
    public void recordBehavior(UserBehavior behavior) {
        userBehaviorMapper.insert(behavior);
    }
    
    public List<UserBehavior> getUserBehaviors(Long userId, String behaviorType, int limit) {
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBehavior::getUserId, userId);
        
        if (behaviorType != null && !behaviorType.isEmpty()) {
            wrapper.eq(UserBehavior::getBehaviorType, behaviorType);
        }
        
        wrapper.orderByDesc(UserBehavior::getCreateTime)
               .last("LIMIT " + limit);
        
        return userBehaviorMapper.selectList(wrapper);
    }
    
    public Map<String, Long> getUserBehaviorStatistics(Long userId) {
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBehavior::getUserId, userId);
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(wrapper);
        
        Map<String, Long> stats = behaviors.stream()
                .collect(Collectors.groupingBy(
                        UserBehavior::getBehaviorType,
                        Collectors.counting()
                ));
        
        return stats;
    }
    
    public List<Map<String, Object>> getPopularActivities(int days, int limit) {
        LocalDateTime startTime = LocalDateTime.now().minusDays(days);
        LambdaQueryWrapper<UserBehavior> wrapper = new LambdaQueryWrapper<>();
        wrapper.ge(UserBehavior::getCreateTime, startTime)
               .isNotNull(UserBehavior::getActivityId)
               .in(UserBehavior::getBehaviorType, "view", "click");
        
        List<UserBehavior> behaviors = userBehaviorMapper.selectList(wrapper);
        
        Map<Long, Long> activityCounts = behaviors.stream()
                .collect(Collectors.groupingBy(
                        UserBehavior::getActivityId,
                        Collectors.counting()
                ));
        
        return activityCounts.entrySet().stream()
                .sorted(Map.Entry.<Long, Long>comparingByValue().reversed())
                .limit(limit)
                .map(entry -> {
                    Map<String, Object> map = new HashMap<>();
                    map.put("activityId", entry.getKey());
                    map.put("viewCount", entry.getValue());
                    return map;
                })
                .collect(Collectors.toList());
    }
}
