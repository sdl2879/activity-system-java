package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.service.RegistrationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 活动报名管理接口控制器
@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {

    // 注入报名服务
    private final RegistrationService registrationService;

    /**
     * 活动报名
     */
    @PostMapping
    public Result<Void> register(@RequestBody RegistrationRequest request) { // 报名请求参数（用户ID+活动ID）
        registrationService.register(request.getUserId(), request.getActivityId());
        return Result.success();
    }

    /**
     * 查询指定用户的所有报名记录
     */
    @GetMapping("/user/{userId}")
    public Result<List<com.campus.activity.entity.Registration>> getUserRegistrations(@PathVariable Long userId) {
        return Result.success(registrationService.getUserRegistrations(userId));
    }

    /**
     * 查询指定用户的报名记录（关联活动信息）
     */
    @GetMapping("/user/{userId}/with-activity")
    public Result<List<com.campus.activity.dto.RegistrationWithActivityDTO>> getUserRegistrationsWithActivity(@PathVariable Long userId) {
        return Result.success(registrationService.getUserRegistrationsWithActivity(userId));
    }

    /**
     * 取消报名
     */
    @DeleteMapping("/{id}")
    public Result<Void> cancelRegistration(@PathVariable Long id) { // 报名记录ID
        registrationService.cancelRegistration(id);
        return Result.success();
    }

    /**
     * 报名签到（更新报名状态为已签到）
     */
    @PostMapping("/{id}/checkin")
    public Result<Void> checkIn(@PathVariable Long id) { // 报名记录ID
        registrationService.checkIn(id);
        return Result.success();
    }

    // 报名请求参数封装（用户ID+活动ID）
    @Data
    static class RegistrationRequest {
        private Long userId; // 用户ID
        private Long activityId; // 活动ID
    }
}