package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.CheckIn;

import java.util.List;

/**
 * 签到业务服务接口
 */
public interface CheckInService {

    /**
     * 活动签到（含重复校验+积分奖励）
     */
    void checkIn(CheckIn checkIn);

    /**
     * 校验用户是否已签到
     */
    boolean hasCheckedIn(Long activityId, Long userId);

    /**
     * 分页查询所有签到记录（可选活动筛选）
     */
    Page<CheckIn> getAllCheckInList(int pageNum, int pageSize, Long activityId);

    /**
     * 分页查询指定活动的签到记录
     */
    Page<CheckIn> getCheckInList(Long activityId, int pageNum, int pageSize);


    /**
     * 查询指定用户的所有签到记录
     */
    List<CheckIn> getUserCheckIns(Long userId);

    /**
     * 查询指定活动的签到人数
     */
    long getCheckInCount(Long activityId);
}