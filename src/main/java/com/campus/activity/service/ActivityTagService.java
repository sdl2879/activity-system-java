package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.ActivityTag;

import java.util.List;

/**
 * 活动标签业务服务接口
 */
public interface ActivityTagService {

    /**
     * 分页查询标签列表（多条件筛选）
     */
    Page<ActivityTag> getTagList(int pageNum, int pageSize, String category, String keyword);

    /**
     * 查询所有启用的标签（不分页）
     */
    List<ActivityTag> getAllTags();

    /**
     * 按分类查询标签
     */
    List<ActivityTag> getTagsByCategory(String category);

    /**
     * 创建标签（校验名称唯一性）
     */
    void createTag(ActivityTag tag);

    /**
     * 更新标签
     */
    void updateTag(ActivityTag tag);

    /**
     * 删除标签
     */
    void deleteTag(Long id);

    /**
     * 增加标签使用次数
     */
    void incrementUsageCount(Long id);
}