package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.SystemLog;
import com.campus.activity.mapper.SystemLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class SystemLogService {
    
    private final SystemLogMapper systemLogMapper;
    
    public void saveLog(SystemLog log) {
        systemLogMapper.insert(log);
    }
    
    public Page<SystemLog> getLogList(int pageNum, int pageSize, String operation, 
                                      LocalDateTime startTime, LocalDateTime endTime) {
        Page<SystemLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemLog> wrapper = new LambdaQueryWrapper<>();
        
        if (operation != null && !operation.isEmpty()) {
            wrapper.like(SystemLog::getOperation, operation);
        }
        
        if (startTime != null) {
            wrapper.ge(SystemLog::getCreateTime, startTime);
        }
        
        if (endTime != null) {
            wrapper.le(SystemLog::getCreateTime, endTime);
        }
        
        wrapper.orderByDesc(SystemLog::getCreateTime);
        
        return systemLogMapper.selectPage(page, wrapper);
    }
    
    public Page<SystemLog> getUserLogs(Long userId, int pageNum, int pageSize) {
        Page<SystemLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SystemLog> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SystemLog::getUserId, userId)
               .orderByDesc(SystemLog::getCreateTime);
        return systemLogMapper.selectPage(page, wrapper);
    }
}
