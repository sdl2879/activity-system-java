package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.vo.TagTreeVO;

import java.util.List;

public interface ActivityTagService extends IService<ActivityTag> {

    // ==================== 分类管理 ====================

    /**
     * 获取标签分类树（一级分类 + 二级标签）
     */
    List<TagTreeVO> getTagTree();

    /**
     * 获取所有分类（一级）
     */
    List<ActivityTag> getCategories();

    /**
     * 创建分类
     */
    void createCategory(ActivityTag category);

    // ==================== 标签管理 ====================

    /**
     * 分页查询标签列表
     * @param categoryId 分类ID（可选）
     */
    Page<ActivityTag> getTagList(int pageNum, int pageSize, Long categoryId, String keyword);

    /**
     * 根据分类ID查询标签（二级）
     */
    List<ActivityTag> getTagsByCategoryId(Long categoryId);

    /**
     * 创建标签（必须指定parentId分类）
     */
    void createTag(ActivityTag tag);

    void updateTag(ActivityTag tag);

    /**
     * 删除标签/分类（分类下有标签时不能删除）
     */
    void deleteTag(Long id);

    void incrementUsageCount(Long id);
}