package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.service.ActivityTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 活动标签管理接口控制器
@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class ActivityTagController {

    // 注入标签服务
    private final ActivityTagService activityTagService;

    /**
     * 分页查询标签列表（支持分类/关键词筛选）
     */
    @GetMapping
    public Result<PageResult<ActivityTag>> getTagList(
            @RequestParam(defaultValue = "1") int pageNum,    // 页码，默认1
            @RequestParam(defaultValue = "20") int pageSize, // 每页条数，默认20
            @RequestParam(required = false) String category, // 标签分类
            @RequestParam(required = false) String keyword) { // 关键词（名称/描述）
        Page<ActivityTag> page = activityTagService.getTagList(pageNum, pageSize, category, keyword);
        return Result.success(PageResult.of(page));
    }

    /**
     * 查询所有启用的标签（不分页）
     */
    @GetMapping("/all")
    public Result<List<ActivityTag>> getAllTags() {
        List<ActivityTag> tags = activityTagService.getAllTags();
        return Result.success(tags);
    }

    /**
     * 按分类查询标签
     */
    @GetMapping("/category/{category}")
    public Result<List<ActivityTag>> getTagsByCategory(@PathVariable String category) { // 分类名称
        List<ActivityTag> tags = activityTagService.getTagsByCategory(category);
        return Result.success(tags);
    }

    /**
     * 创建标签（仅管理员可操作）
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createTag(@RequestBody ActivityTag tag) { // 标签信息
        activityTagService.createTag(tag);
        return Result.success();
    }

    /**
     * 更新标签（仅管理员可操作）
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody ActivityTag tag) {
        tag.setId(id); // 绑定更新ID
        activityTagService.updateTag(tag);
        return Result.success();
    }

    /**
     * 删除标签（仅管理员可操作）
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteTag(@PathVariable Long id) {
        activityTagService.deleteTag(id);
        return Result.success();
    }
}