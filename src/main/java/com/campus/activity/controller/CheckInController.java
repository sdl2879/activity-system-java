package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.CheckIn;
import com.campus.activity.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/check-in")
@RequiredArgsConstructor
public class CheckInController {
    
    private final CheckInService checkInService;
    
    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> checkIn(@RequestBody CheckIn checkIn) {
        checkInService.checkIn(checkIn);
        return Result.success();
    }
    
    @GetMapping("/check")
    public Result<Boolean> hasCheckedIn(@RequestParam Long activityId, @RequestParam Long userId) {
        boolean hasChecked = checkInService.hasCheckedIn(activityId, userId);
        return Result.success(hasChecked);
    }
    
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<CheckIn>> getAllCheckInList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long activityId) {
        Page<CheckIn> page = checkInService.getAllCheckInList(pageNum, pageSize, activityId);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/activity/{activityId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<CheckIn>> getCheckInList(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        Page<CheckIn> page = checkInService.getCheckInList(activityId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/user/{userId}")
    public Result<List<CheckIn>> getUserCheckIns(@PathVariable Long userId) {
        List<CheckIn> checkIns = checkInService.getUserCheckIns(userId);
        return Result.success(checkIns);
    }
    
    @GetMapping("/count/{activityId}")
    public Result<Long> getCheckInCount(@PathVariable Long activityId) {
        long count = checkInService.getCheckInCount(activityId);
        return Result.success(count);
    }
}
