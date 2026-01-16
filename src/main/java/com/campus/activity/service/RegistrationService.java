package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationService {
    
    private final RegistrationMapper registrationMapper;
    private final ActivityMapper activityMapper;
    private final RecommendService recommendService;
    
    @Transactional
    public void register(Long userId, Long activityId) {
        if (userId == null || activityId == null) {
            throw new RuntimeException("用户或活动信息为空");
        }
        Registration existReg = registrationMapper.selectOne(
            new LambdaQueryWrapper<Registration>()
                .eq(Registration::getUserId, userId)
                .eq(Registration::getActivityId, activityId)
        );
        
        if (existReg != null) {
            throw new RuntimeException("已报名该活动");
        }
        
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动人数已满");
        }
        
        Registration registration = new Registration();
        registration.setUserId(userId);
        registration.setActivityId(activityId);
        registration.setStatus(0);
        registrationMapper.insert(registration);
        
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityMapper.updateById(activity);
        
        // 用户报名后清除推荐缓存，以便重新计算推荐
        recommendService.clearUserRecommendCache(userId);
    }
    
    public List<Registration> getUserRegistrations(Long userId) {
        return registrationMapper.selectList(
            new LambdaQueryWrapper<Registration>()
                .eq(Registration::getUserId, userId)
                .orderByDesc(Registration::getCreateTime)
        );
    }
    
    public List<com.campus.activity.dto.RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId) {
        List<Registration> registrations = registrationMapper.selectList(
            new LambdaQueryWrapper<Registration>()
                .eq(Registration::getUserId, userId)
                .orderByDesc(Registration::getCreateTime)
        );
        
        return registrations.stream()
            .map(registration -> {
                Activity activity = activityMapper.selectById(registration.getActivityId());
                return com.campus.activity.dto.RegistrationWithActivityDTO.from(registration, activity);
            })
            .collect(java.util.stream.Collectors.toList());
    }
    
    @Transactional
    public void cancelRegistration(Long registrationId) {
        Registration registration = registrationMapper.selectById(registrationId);
        if (registration != null) {
            registration.setStatus(2);
            registrationMapper.updateById(registration);
            
            Activity activity = activityMapper.selectById(registration.getActivityId());
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityMapper.updateById(activity);
            
            // 取消报名后清除推荐缓存
            recommendService.clearUserRecommendCache(registration.getUserId());
        }
    }
    
    @Transactional
    public void checkIn(Long registrationId) {
        Registration registration = registrationMapper.selectById(registrationId);
        if (registration == null) {
            throw new RuntimeException("报名记录不存在");
        }
        if (registration.getStatus() == 1) {
            throw new RuntimeException("已签到");
        }
        if (registration.getStatus() == 2) {
            throw new RuntimeException("已取消报名");
        }
        
        registration.setStatus(1);
        registrationMapper.updateById(registration);
    }
}
