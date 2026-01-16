package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.service.RegistrationService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/registrations")
@RequiredArgsConstructor
public class RegistrationController {
    
    private final RegistrationService registrationService;
    
    @PostMapping
    public Result<Void> register(@RequestBody RegistrationRequest request) {
        registrationService.register(request.getUserId(), request.getActivityId());
        return Result.success();
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<com.campus.activity.entity.Registration>> getUserRegistrations(@PathVariable Long userId) {
        return Result.success(registrationService.getUserRegistrations(userId));
    }
    
    @GetMapping("/user/{userId}/with-activity")
    public Result<List<com.campus.activity.dto.RegistrationWithActivityDTO>> getUserRegistrationsWithActivity(@PathVariable Long userId) {
        return Result.success(registrationService.getUserRegistrationsWithActivity(userId));
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> cancelRegistration(@PathVariable Long id) {
        registrationService.cancelRegistration(id);
        return Result.success();
    }
    
    @PostMapping("/{id}/checkin")
    public Result<Void> checkIn(@PathVariable Long id) {
        registrationService.checkIn(id);
        return Result.success();
    }

    @Data
    static class RegistrationRequest {
        private Long userId;
        private Long activityId;
    }
}
