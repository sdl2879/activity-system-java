package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {
    
    private final RecommendService recommendService;
    
    @GetMapping
    public Result<List<Activity>> getRecommendedActivities(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(recommendService.getRecommendedActivities(userId, limit));
    }
}
