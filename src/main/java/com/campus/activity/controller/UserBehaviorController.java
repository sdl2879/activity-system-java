package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.UserBehavior;
import com.campus.activity.service.UserBehaviorService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/behaviors")
@RequiredArgsConstructor
public class UserBehaviorController {
    
    private final UserBehaviorService userBehaviorService;
    
    @PostMapping
    public Result<Void> recordBehavior(@RequestBody UserBehavior behavior) {
        userBehaviorService.recordBehavior(behavior);
        return Result.success();
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<UserBehavior>> getUserBehaviors(
            @PathVariable Long userId,
            @RequestParam(required = false) String behaviorType,
            @RequestParam(defaultValue = "50") int limit) {
        List<UserBehavior> behaviors = userBehaviorService.getUserBehaviors(userId, behaviorType, limit);
        return Result.success(behaviors);
    }
    
    @GetMapping("/statistics/{userId}")
    public Result<Map<String, Long>> getUserBehaviorStatistics(@PathVariable Long userId) {
        Map<String, Long> stats = userBehaviorService.getUserBehaviorStatistics(userId);
        return Result.success(stats);
    }
    
    @GetMapping("/popular")
    public Result<List<Map<String, Object>>> getPopularActivities(
            @RequestParam(defaultValue = "7") int days,
            @RequestParam(defaultValue = "10") int limit) {
        List<Map<String, Object>> activities = userBehaviorService.getPopularActivities(days, limit);
        return Result.success(activities);
    }
}
