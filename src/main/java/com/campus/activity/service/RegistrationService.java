package com.campus.activity.service;

import com.campus.activity.entity.Registration;

import java.util.List;

/**
 * 活动报名业务服务接口
 */
public interface RegistrationService {

    /**
     * 活动报名（事务控制，包含人数校验、重复报名校验）
     */
    void register(Long userId, Long activityId);

    /**
     * 查询指定用户的报名记录
     */
    List<Registration> getUserRegistrations(Long userId);

    /**
     * 查询指定用户的报名记录（关联活动信息）
     */
    List<com.campus.activity.dto.RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId);

    /**
     * 取消报名（事务控制，更新活动参与人数+清除推荐缓存）
     */
    void cancelRegistration(Long registrationId);

    /**
     * 报名签到（更新报名状态为已签到）
     */
    void checkIn(Long registrationId);
}