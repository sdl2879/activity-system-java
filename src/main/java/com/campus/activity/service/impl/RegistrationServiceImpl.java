package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.dto.RegistrationWithActivityDTO;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl extends ServiceImpl<RegistrationMapper, Registration> implements RegistrationService {

    private final RegistrationMapper registrationMapper;
    private final ActivityMapper activityMapper;

    // ================= 统计方法实现 =================

    @Override
    public Map<Long, Integer> countGroupByActivityIds(List<Long> activityIds) {
        if (activityIds == null || activityIds.isEmpty()) {
            return Map.of();
        }
        return registrationMapper.countGroupByActivityIds(activityIds);
    }

    @Override
    public Integer countValidRegistrations(Long activityId) {
        if (activityId == null) {
            return 0;
        }
        Integer count = registrationMapper.countValidRegistrations(activityId);
        return count != null ? count : 0;
    }

    // ================= 【核心修复】业务方法实现 =================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(Long userId, Long activityId) {
        if (userId == null || activityId == null) {
            throw new IllegalArgumentException("用户ID和活动ID不能为空");
        }

        // 1. 检查活动是否存在
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }

        // 2. 检查人数限制
        if (activity.getMaxParticipants() != null && activity.getMaxParticipants() > 0) {
            int currentCount = countValidRegistrations(activityId);
            if (currentCount >= activity.getMaxParticipants()) {
                throw new RuntimeException("活动人数已满");
            }
        }

        // 3. 检查是否重复报名 (排除已取消的记录，2为取消)
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId)
                .eq(Registration::getActivityId, activityId)
                .ne(Registration::getStatus, 2); // ✅ 修改：2为已取消
        Long count = this.count(wrapper);
        if (count > 0) {
            throw new RuntimeException("您已报名该活动");
        }

        // 4. 保存报名记录 ✅ 修复：0=已报名
        Registration registration = new Registration();
        registration.setUserId(userId);
        registration.setActivityId(activityId);
        registration.setStatus(0); // ✅ 修复：0=已报名（不是1）
        registration.setCheckInType("manual");
        registration.setCreateTime(LocalDateTime.now());

        this.save(registration);
    }

    @Override
    public List<Registration> getUserRegistrations(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId)
                .ne(Registration::getStatus, 2) // ✅ 修改：2为已取消
                .orderByDesc(Registration::getCreateTime);
        return this.list(wrapper);
    }

    @Override
    public List<RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<Registration> regWrapper = new LambdaQueryWrapper<>();
        regWrapper.eq(Registration::getUserId, userId)
                .ne(Registration::getStatus, 2) // ✅ 修改：2为已取消
                .orderByDesc(Registration::getCreateTime);
        List<Registration> registrations = this.list(regWrapper);

        if (registrations.isEmpty()) {
            return new ArrayList<>();
        }

        List<Long> activityIds = registrations.stream()
                .map(Registration::getActivityId)
                .distinct()
                .collect(Collectors.toList());

        List<Activity> activities = activityMapper.selectBatchIds(activityIds);
        Map<Long, Activity> activityMap = activities.stream()
                .collect(Collectors.toMap(Activity::getId, a -> a, (k1, k2) -> k1));

        List<RegistrationWithActivityDTO> result = new ArrayList<>(registrations.size());
        for (Registration reg : registrations) {
            RegistrationWithActivityDTO dto = new RegistrationWithActivityDTO();
            dto.setId(reg.getId());
            dto.setUserId(reg.getUserId());
            dto.setActivityId(reg.getActivityId());
            dto.setStatus(reg.getStatus());
            dto.setCreateTime(reg.getCreateTime());
            dto.setActivity(activityMap.get(reg.getActivityId()));
            result.add(dto);
        }

        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void cancelRegistration(Long registrationId) {
        if (registrationId == null) {
            throw new IllegalArgumentException("报名ID不能为空");
        }
        Registration registration = this.getById(registrationId);
        if (registration == null) {
            throw new RuntimeException("报名记录不存在");
        }
        // ✅ 修复：2=已取消（不是-1）
        registration.setStatus(2);
        this.updateById(registration);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void checkIn(Long registrationId) {
        if (registrationId == null) {
            throw new IllegalArgumentException("报名ID不能为空");
        }
        Registration registration = this.getById(registrationId);
        if (registration == null) {
            throw new RuntimeException("报名记录不存在");
        }
        // ✅ 修复：1=已签到（不是2）
        registration.setStatus(1);
        registration.setCheckInTime(LocalDateTime.now());
        registration.setCheckInType("manual");
        this.updateById(registration);
    }
}