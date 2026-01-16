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

@RestController
@RequestMapping("/api/tags")
@RequiredArgsConstructor
public class ActivityTagController {
    
    private final ActivityTagService activityTagService;
    
    @GetMapping
    public Result<PageResult<ActivityTag>> getTagList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "20") int pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword) {
        Page<ActivityTag> page = activityTagService.getTagList(pageNum, pageSize, category, keyword);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/all")
    public Result<List<ActivityTag>> getAllTags() {
        List<ActivityTag> tags = activityTagService.getAllTags();
        return Result.success(tags);
    }
    
    @GetMapping("/category/{category}")
    public Result<List<ActivityTag>> getTagsByCategory(@PathVariable String category) {
        List<ActivityTag> tags = activityTagService.getTagsByCategory(category);
        return Result.success(tags);
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createTag(@RequestBody ActivityTag tag) {
        activityTagService.createTag(tag);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateTag(@PathVariable Long id, @RequestBody ActivityTag tag) {
        tag.setId(id);
        activityTagService.updateTag(tag);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteTag(@PathVariable Long id) {
        activityTagService.deleteTag(id);
        return Result.success();
    }
}
