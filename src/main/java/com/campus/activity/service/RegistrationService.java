package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.activity.entity.Registration;
import com.campus.activity.dto.RegistrationWithActivityDTO;

import java.util.List;
import java.util.Map;

public interface RegistrationService extends IService<Registration> {

    // ================= 统计方法 =================

    /**
     * 批量统计每个活动的有效报名人数
     */
    Map<Long, Integer> countGroupByActivityIds(List<Long> activityIds);

    /**
     * 单条统计有效报名人数
     */
    Integer countValidRegistrations(Long activityId);

    // ================= 【核心修复】业务操作方法 =================
    // 如果编译报错找不到 RegistrationWithActivityDTO，请确保已创建该 DTO 类

    /**
     * 用户报名参加活动
     * @param userId 用户ID
     * @param activityId 活动ID
     */
    void register(Long userId, Long activityId);

    /**
     * 查询指定用户的所有报名记录
     * @param userId 用户ID
     * @return 报名记录列表
     */
    List<Registration> getUserRegistrations(Long userId);

    /**
     * 查询指定用户的报名记录（包含关联的活动信息）
     * @param userId 用户ID
     * @return DTO列表
     */
    List<RegistrationWithActivityDTO> getUserRegistrationsWithActivity(Long userId);

    /**
     * 取消报名 (逻辑删除)
     * @param registrationId 报名记录ID
     */
    void cancelRegistration(Long registrationId);

    /**
     * 签到 (更新状态为已签到)
     * @param registrationId 报名记录ID
     */
    void checkIn(Long registrationId);
}