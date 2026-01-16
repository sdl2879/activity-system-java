package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.SystemLog;
import com.campus.activity.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor
public class SystemLogController {
    
    private final SystemLogService systemLogService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<PageResult<SystemLog>> getLogList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {
        Page<SystemLog> page = systemLogService.getLogList(pageNum, pageSize, operation, startTime, endTime);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<SystemLog>> getUserLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {
        Page<SystemLog> page = systemLogService.getUserLogs(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}
