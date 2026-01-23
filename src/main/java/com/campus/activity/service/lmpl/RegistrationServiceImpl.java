package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.RecommendService;
import com.campus.activity.service.RegistrationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// 活动报名业务服务实现类
@Service
@RequiredArgsConstructor
public class RegistrationServiceImpl implements RegistrationService {

    // 注入依赖
    private final RegistrationMapper registrationMapper;
    private final ActivityMapper activityMapper;
    private final RecommendService recommendService;

    /**
     * 活动报名（事务控制）
     * 校验：非空、重复报名、活动存在、人数上限
     * 操作：新增报名记录+更新活动参与人数+清除推荐缓存
     */
    @Override
    @Transactional
    public void register(Long userId, Long activityId) {
        // 非空校验
        if (userId == null || activityId == null) {
            throw new RuntimeException("用户或活动信息为空");
        }

        // 校验是否已报名
        Registration existReg = registrationMapper.selectOne(
                new LambdaQueryWrapper<Registration>()
                        .eq(Registration::getUserId, userId)
                        .eq(Registration::getActivityId, activityId)
        );
        if (existReg != null) {
            throw new RuntimeException("已报名该活动");
        }

        // 校验活动是否存在、人数是否已满
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new RuntimeException("活动不存在");
        }
        if (activity.getCurrentParticipants() >= activity.getMaxParticipants()) {
            throw new RuntimeException("活动人数已满");
        }

        // 新增报名记录
        Registration registration = new Registration();
        registration.setUserId(userId);
        registration.setActivityId(activityId);
        registration.setStatus(0); // 已报名状态
        registrationMapper.insert(registration);

        // 更新活动当前参与人数
        activity.setCurrentParticipants(activity.getCurrentParticipants() + 1);
        activityMapper.updateById(activity);

        // 清除推荐缓存，重新计算
        recommendService.clearUserRecommendCache(userId);
    }

    @Override
    public List<Registration> getUserRegistrations(Long userId) {
        // 查询用户所有报名记录，按创建时间降序
        return registrationMapper.selectList(
                new LambdaQueryWrapper<Registration>()
                        .eq(Registration::getUserId, userId)
                        .orderByDesc(Registration::getCreateTime)
        );
    }

    @Override
    public List<com.campus.activity.dto.RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId) {
        // 查询报名记录并关联活动信息，转换为DTO返回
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

    /**
     * 取消报名（事务控制）
     * 操作：更新报名状态+减少活动参与人数+清除推荐缓存
     */
    @Override
    @Transactional
    public void cancelRegistration(Long registrationId) {
        Registration registration = registrationMapper.selectById(registrationId);
        if (registration != null) {
            // 更新报名状态为已取消
            registration.setStatus(2);
            registrationMapper.updateById(registration);

            // 减少活动当前参与人数
            Activity activity = activityMapper.selectById(registration.getActivityId());
            activity.setCurrentParticipants(activity.getCurrentParticipants() - 1);
            activityMapper.updateById(activity);

            // 清除推荐缓存
            recommendService.clearUserRecommendCache(registration.getUserId());
        }
    }

    /**
     * 报名签到（事务控制）
     * 校验：报名记录存在、未签到、未取消
     */
    @Override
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

        // 更新报名状态为已签到
        registration.setStatus(1);
        registrationMapper.updateById(registration);
    }
}