package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.service.ActivityTagService;
import com.campus.activity.vo.TagTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 活动标签管理接口控制器
 * 支持分类和标签的层级管理
 */
@RestController
@RequestMapping("/api/tags")  // ✅ 修复：添加 /api 前缀
@RequiredArgsConstructor
public class ActivityTagController {

    private final ActivityTagService activityTagService;

    // ==================== 分类管理 ====================

    /**
     * 获取标签分类树（一级分类 + 二级标签）
     * 返回树形结构供前端选择
     */
    @GetMapping("/tree")
    public Result<List<TagTreeVO>> getTagTree() {
        List<TagTreeVO> tree = activityTagService.getTagTree();
        return Result.success(tree);
    }

    /**
     * 获取所有分类（一级）
     */
    @GetMapping("/categories")
    public Result<List<ActivityTag>> getAllCategories() {
        List<ActivityTag> categories = activityTagService.getCategories();
        return Result.success(categories);
    }

    /**
     * 创建分类（仅管理员）
     */
    @PostMapping("/category")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createCategory(@RequestBody ActivityTag category) {
        activityTagService.createCategory(category);
        return Result.success();
    }

    // ==================== 标签管理 ====================

    /**
     * 分页查询标签列表
     */
    @GetMapping
    public Result<PageResult<ActivityTag>> getTagList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String keyword) {
        Page<ActivityTag> page = activityTagService.getTagList(pageNum, pageSize, categoryId, keyword);
        return Result.success(PageResult.of(page));
    }

    /**
     * 根据分类ID查询标签（二级）
     */
    @GetMapping("/by-category/{categoryId}")
    public Result<List<ActivityTag>> getTagsByCategoryId(@PathVariable Long categoryId) {
        List<ActivityTag> tags = activityTagService.getTagsByCategoryId(categoryId);
        return Result.success(tags);
    }

    /**
     * 创建标签（指定分类，仅管理员）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createTag(@RequestBody ActivityTag tag) {
        // 校验必须指定分类
        if (tag.getParentId() == null) {
            return Result.error("必须指定所属分类");
        }
        activityTagService.createTag(tag);
        return Result.success();
    }

    /**
     * 更新标签/分类
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody ActivityTag tag) {
        tag.setId(id);
        activityTagService.updateTag(tag);
        return Result.success();
    }

    /**
     * 删除标签/分类
     * 注意：分类下有标签时不能删除
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteTag(@PathVariable Long id) {
        activityTagService.deleteTag(id);
        return Result.success();
    }
}