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

@RestController
@RequestMapping("/api/feedback")
@RequiredArgsConstructor
public class FeedbackController {
    
    private final FeedbackService feedbackService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> submitFeedback(@RequestBody Feedback feedback) {
        feedbackService.submitFeedback(feedback);
        return Result.success();
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<Feedback>> getAllFeedbackList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long activityId) {
        Page<Feedback> page = feedbackService.getAllFeedbackList(pageNum, pageSize, activityId);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/activity/{activityId}")
    public Result<PageResult<Feedback>> getFeedbackList(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<Feedback> page = feedbackService.getFeedbackList(activityId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/statistics/{activityId}")
    public Result<Map<String, Object>> getFeedbackStatistics(@PathVariable Long activityId) {
        Map<String, Object> stats = feedbackService.getFeedbackStatistics(activityId);
        return Result.success(stats);
    }
}
