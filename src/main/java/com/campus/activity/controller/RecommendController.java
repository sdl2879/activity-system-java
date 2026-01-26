package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.service.RecommendService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 智能推荐接口控制器
@RestController
@RequestMapping("/api/recommend")
@RequiredArgsConstructor
public class RecommendController {

    // 注入推荐服务
    private final RecommendService recommendService;

    /**
     * 获取用户个性化活动推荐列表
     * @param userId 用户ID（必传）
     * @param limit 推荐数量（默认10条）
     * @return 推荐活动列表
     */
    @GetMapping
    public Result<List<Activity>> getRecommendedActivities(
            @RequestParam Long userId,
            @RequestParam(defaultValue = "10") int limit) {
        return Result.success(recommendService.getRecommendedActivities(userId, limit));
    }
}