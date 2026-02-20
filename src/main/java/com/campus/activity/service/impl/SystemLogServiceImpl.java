package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.SystemLog;
import com.campus.activity.mapper.SystemLogMapper;
import com.campus.activity.service.SystemLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 系统日志服务实现类
 */
@Service
@RequiredArgsConstructor
public class SystemLogServiceImpl implements SystemLogService {

    // 注入日志Mapper
    private final SystemLogMapper systemLogMapper;

    @Override
    public void saveLog(SystemLog log) {
        systemLogMapper.insert(log);
    }

    @Override
    public Page<SystemLog> getLogList(int pageNum, int pageSize, String operation,
                                      LocalDateTime startTime, LocalDateTime endTime) {
        Page<SystemLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemLog> wrapper = new LambdaQueryWrapper<>();

        // 按操作类型模糊筛选
        if (operation != null && !operation.isEmpty()) {
            wrapper.like(SystemLog::getOperation, operation);
        }

        // 按开始时间筛选（大于等于）
        if (startTime != null) {
            wrapper.ge(SystemLog::getCreateTime, startTime);
        }

        // 按结束时间筛选（小于等于）
        if (endTime != null) {
            wrapper.le(SystemLog::getCreateTime, endTime);
        }

        // 按创建时间降序排序
        wrapper.orderByDesc(SystemLog::getCreateTime);

        return systemLogMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<SystemLog> getUserLogs(Long userId, int pageNum, int pageSize) {
        Page<SystemLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemLog> wrapper = new LambdaQueryWrapper<>();
        // 筛选指定用户的日志，按创建时间降序
        wrapper.eq(SystemLog::getUserId, userId)
                .orderByDesc(SystemLog::getCreateTime);
        return systemLogMapper.selectPage(page, wrapper);
    }
}