package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.RegistrationService;
import com.campus.activity.dto.RegistrationWithActivityDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {
    private final RegistrationMapper registrationMapper;

    @Override
    public void register(Long userId, Long activityId) {
        // 原有报名逻辑...
    }

    @Override
    public List<Registration> getUserRegistrations(Long userId) {
        return null; // 原有逻辑
    }

    @Override
    public List<RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId) {
        return null; // 原有逻辑
    }

    @Override
    @Transactional
    public void cancelRegistration(Long registrationId) {
        // 原有取消逻辑...
    }

    @Override
    public void checkIn(Long registrationId) {
        // 原有签到逻辑...
    }

    @Override
    public int countValidRegistrations(Long activityId) {
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId)
                .ne(Registration::getStatus, 2); // 假设 2 是已取消，根据实际情况调整
        return registrationMapper.selectCount(wrapper);
    }
}