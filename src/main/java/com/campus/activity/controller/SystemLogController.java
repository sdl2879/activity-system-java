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

/**
 * 系统日志管理控制器
 * 功能：提供日志的分页查询接口，支持按操作类型、时间范围及用户ID筛选。
 */
@RestController
@RequestMapping("/api/logs")
@RequiredArgsConstructor // Lombok 注解：自动注入 final 字段构造器
public class SystemLogController {

    private final SystemLogService systemLogService;

    /**
     * 分页查询系统日志列表
     * 权限要求：院系管理员 (COLLEGE_ADMIN) 或 超级管理员 (SUPER_ADMIN)
     *
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @param operation 筛选操作类型 (可选)
     * @param startTime 开始时间 (格式：yyyy-MM-dd HH:mm:ss)
     * @param endTime 结束时间 (格式：yyyy-MM-dd HH:mm:ss)
     * @return 分页日志数据
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<PageResult<SystemLog>> getLogList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String operation,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime startTime,
            @RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss") LocalDateTime endTime) {

        // 调用服务层进行条件分页查询
        Page<SystemLog> page = systemLogService.getLogList(pageNum, pageSize, operation, startTime, endTime);
        return Result.success(PageResult.of(page));
    }

    /**
     * 查询指定用户的操作日志
     * 权限要求：活动组织者 (ORGANIZER)、院系管理员 或 超级管理员
     *
     * @param userId 目标用户ID
     * @param pageNum 当前页码
     * @param pageSize 每页条数
     * @return 该用户的分页日志数据
     */
    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<PageResult<SystemLog>> getUserLogs(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize) {

        // 调用服务层查询指定用户日志
        Page<SystemLog> page = systemLogService.getUserLogs(userId, pageNum, pageSize);
        return Result.success(PageResult.of(page));
    }
}