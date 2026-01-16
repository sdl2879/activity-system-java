package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.CheckIn;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.CheckInMapper;
import com.campus.activity.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CheckInService {
    
    private final CheckInMapper checkInMapper;
    private final ActivityMapper activityMapper;
    private final UserMapper userMapper;
    
    @Transactional
    public void checkIn(CheckIn checkIn) {
        // 检查是否已签到
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getActivityId, checkIn.getActivityId())
               .eq(CheckIn::getUserId, checkIn.getUserId());
        
        if (checkInMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("已签到，请勿重复签到");
        }
        
        checkIn.setCheckInTime(LocalDateTime.now());
        checkInMapper.insert(checkIn);

        Activity activity = activityMapper.selectById(checkIn.getActivityId());
        if (activity != null && activity.getScore() != null && activity.getScore() > 0) {
            User user = userMapper.selectById(checkIn.getUserId());
            if (user != null) {
                int currentPoints = user.getPoints() == null ? 0 : user.getPoints();
                user.setPoints(currentPoints + activity.getScore());
                userMapper.updateById(user);
            }
        }
    }
    
    public boolean hasCheckedIn(Long activityId, Long userId) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getActivityId, activityId)
               .eq(CheckIn::getUserId, userId);
        return checkInMapper.selectCount(wrapper) > 0;
    }
    
    public Page<CheckIn> getAllCheckInList(int pageNum, int pageSize, Long activityId) {
        Page<CheckIn> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) {
            wrapper.eq(CheckIn::getActivityId, activityId);
        }
        wrapper.orderByDesc(CheckIn::getCheckInTime);
        return checkInMapper.selectPage(page, wrapper);
    }
    
    public Page<CheckIn> getCheckInList(Long activityId, int pageNum, int pageSize) {
        Page<CheckIn> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getActivityId, activityId)
               .orderByDesc(CheckIn::getCheckInTime);
        return checkInMapper.selectPage(page, wrapper);
    }
    
    public List<CheckIn> getUserCheckIns(Long userId) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getUserId, userId)
               .orderByDesc(CheckIn::getCheckInTime);
        return checkInMapper.selectList(wrapper);
    }
    
    public long getCheckInCount(Long activityId) {
        LambdaQueryWrapper<CheckIn> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(CheckIn::getActivityId, activityId);
        return checkInMapper.selectCount(wrapper);
    }
}
