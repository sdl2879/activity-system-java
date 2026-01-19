package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.SystemLog;

import java.time.LocalDateTime;

/**
 * 系统日志服务接口
 */
public interface SystemLogService {

    /**
     * 保存系统日志
     */
    void saveLog(SystemLog log);

    /**
     * 分页查询系统日志列表（多条件筛选）
     */
    Page<SystemLog> getLogList(int pageNum, int pageSize, String operation,
                               LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 分页查询指定用户的日志
     */
    Page<SystemLog> getUserLogs(Long userId, int pageNum, int pageSize);
}