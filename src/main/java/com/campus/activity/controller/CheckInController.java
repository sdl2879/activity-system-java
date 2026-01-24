package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.CheckIn;
import com.campus.activity.service.CheckInService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;


/**
 * 签到接口控制器
 *
 * 1. 签到接口 (POST /api/check-in)
 * 2. 检查是否已签到 (GET /api/check-in/check)
 * 3. 管理员签到列表 (GET /api/check-in)
 * 4. 活动签到列表 (GET /api/check-in/activity/{activityId})
 * 5. 用户签到记录 (GET /api/check-in/user/{userId})
 */
@RestController
@RequestMapping("/api/check-in")
@RequiredArgsConstructor
public class CheckInController {

    private final CheckInService checkInService;

    @PostMapping
    @PreAuthorize("hasAnyRole('STUDENT', 'ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> checkIn(@RequestBody CheckIn checkIn) {
        checkInService.checkIn(checkIn); // 核心签到逻辑
        return Result.success();
    }

    @GetMapping("/check")
    public Result<Boolean> hasCheckedIn(@RequestParam Long activityId, @RequestParam Long userId) {
        return Result.success(checkInService.hasCheckedIn(activityId, userId));
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<CheckIn>> getAllCheckInList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) Long activityId) {
        return Result.success(PageResult.of(checkInService.getAllCheckInList(pageNum, pageSize, activityId)));
    }

    // 其他接口同理...
}