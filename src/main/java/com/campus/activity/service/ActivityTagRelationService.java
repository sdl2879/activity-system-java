package com.campus.activity.service;

import java.util.List;
import java.util.Map;

public interface ActivityTagRelationService {

    /**
     * 给活动绑定标签（传标签ID列表）
     * @param activityId 活动ID
     * @param tagIds 标签ID列表 [22, 28]
     */
    boolean bindTagsToActivity(Long activityId, List<Long> tagIds);

    /**
     * 解除活动与某个标签的关联
     */
    boolean unbindTag(Long activityId, Long tagId);

    /**
     * 批量更新活动的标签（全量替换）
     */
    boolean updateActivityTags(Long activityId, List<Long> tagIds);

    /**
     * 获取某活动已绑定的所有标签详情（带分类信息）
     */
    List<Map<String, Object>> getTagDetailsByActivityId(Long activityId);

    /**
     * 获取系统热门标签统计
     */
    List<Map<String, Object>> getHotTags(int limit);
}