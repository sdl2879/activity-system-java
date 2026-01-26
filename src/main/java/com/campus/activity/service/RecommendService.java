package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import java.util.List;

/**
 * 智能推荐服务接口
 * 定义推荐相关核心业务方法
 */
public interface RecommendService {

    /**
     * 获取用户个性化推荐活动列表
     * 混合推荐策略：基于内容 + 协同过滤 + 热度 + 时间衰减
     * @param userId 用户ID
     * @param limit 推荐结果数量上限
     * @return 推荐的活动列表
     */
    List<Activity> getRecommendedActivities(Long userId, int limit);

    /**
     * 清除指定用户的推荐缓存
     * @param userId 用户ID
     */
    void clearUserRecommendCache(Long userId);
}