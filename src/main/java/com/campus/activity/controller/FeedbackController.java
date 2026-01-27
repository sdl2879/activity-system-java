package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.Feedback;
import com.campus.activity.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// 活动反馈接口控制器
@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {

    // 注入反馈服务
    private final FeedbackService feedbackService;

    /**
     * 提交活动反馈（学生/组织者/管理员均可操作）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> submitFeedback(@RequestBody Feedback feedback) {
        feedbackService.submitFeedback(feedback);
        return Result.success();
    }

    /**
     * 管理员分页查询所有反馈（可选活动筛选）
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<Feedback>> getAllFeedbackList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long activityId) {
        Page<Feedback> page = feedbackService.getAllFeedbackList(pageNum, pageSize, activityId);
        return Result.success(PageResult.of(page));
    }

    /**
     * 分页查询指定活动的反馈
     */
    @GetMapping("/activity/{activityId}")
    public Result<PageResult<Feedback>> getFeedbackList(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Feedback> page = feedbackService.getFeedbackList(activityId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }

    /**
     * 查询指定活动的反馈统计数据（评分/推荐率等）
     */
    @GetMapping("/statistics/{activityId}")
    public Result<Map<String, Object>> getFeedbackStatistics(@PathVariable Long activityId) {
        Map<String, Object> stats = feedbackService.getFeedbackStatistics(activityId);
        return Result.success(stats);
    }
}