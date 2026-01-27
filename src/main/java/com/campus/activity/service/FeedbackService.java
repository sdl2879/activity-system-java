package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Feedback;

import java.util.Map;

public interface FeedbackService {
    /**
     * 提交活动反馈
     * @param feedback 反馈实体
     */
    void submitFeedback(Feedback feedback);

    /**
     * 分页查询所有反馈（可按活动ID筛选）
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param activityId 活动ID（可选）
     * @return 分页反馈列表
     */
    Page<Feedback> getAllFeedbackList(int pageNum, int pageSize, Long activityId);

    /**
     * 分页查询指定活动的反馈
     * @param activityId 活动ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 分页反馈列表
     */
    Page<Feedback> getFeedbackList(Long activityId, int pageNum, int pageSize);

    /**
     * 获取指定活动的反馈统计数据
     * @param activityId 活动ID
     * @return 统计结果（数量、平均分、推荐率等）
     */
    Map<String, Object> getFeedbackStatistics(Long activityId);
}