package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.Activity;
import com.campus.activity.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {
    
    private final ActivityService activityService;
    
    @GetMapping
    public Result<PageResult<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Integer status) {
        Page<Activity> page = activityService.getActivityList(pageNum, pageSize, category, keyword, status);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        return Result.success(activityService.getActivityById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> createActivity(@RequestBody Activity activity) {
        activityService.createActivity(activity);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateActivity(activity);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }
    
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> auditActivity(@PathVariable Long id, 
                                      @RequestParam Integer auditStatus,
                                      @RequestParam(required = false) String auditRemark) {
        activityService.auditActivity(id, auditStatus, auditRemark);
        return Result.success();
    }
}
