package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.Activity;
import com.campus.activity.service.ActivityService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

// 活动管理接口控制器（RESTful风格）
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    // 注入活动服务
    private final ActivityService activityService;

    /**
     * 分页查询活动列表（支持多条件筛选）
     * 无需权限，所有登录用户均可访问
     */
    @GetMapping
    public Result<PageResult<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") int pageNum,    // 页码，默认1
            @RequestParam(defaultValue = "10") int pageSize, // 每页条数，默认10
            @RequestParam(required = false) String category, // 活动分类
            @RequestParam(required = false) String keyword,  // 关键词（标题/描述）
            @RequestParam(required = false) Integer status) { // 活动状态
        Page<Activity> page = activityService.getActivityList(pageNum, pageSize, category, keyword, status);
        return Result.success(PageResult.of(page)); // 转换为自定义分页结果返回
    }

    /**
     * 根据ID查询活动详情
     * 无需权限，所有登录用户均可访问
     */
    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) { // 活动ID
        return Result.success(activityService.getActivityById(id));
    }

    /**
     * 创建活动
     * 权限：组织者/学院管理员/超级管理员
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> createActivity(@RequestBody Activity activity) { // 活动信息
        activityService.createActivity(activity);
        return Result.success();
    }

    /**
     * 更新活动信息
     * 权限：组织者/学院管理员/超级管理员
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ORGANIZER', 'COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id); // 确保更新的是指定ID的活动
        activityService.updateActivity(activity);
        return Result.success();
    }

    /**
     * 删除活动
     * 权限：仅学院管理员/超级管理员
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }

    /**
     * 审核-活动
     * 权限：仅学院管理员/超级管理员
     */
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN', 'SUPER_ADMIN')")
    public Result<Void> auditActivity(@PathVariable Long id,
                                      @RequestParam Integer auditStatus, // 审核状态：0-待审核 1-通过 2-拒绝
                                      @RequestParam(required = false) String auditRemark) { // 审核备注（可选）
        activityService.auditActivity(id, auditStatus, auditRemark);
        return Result.success();
    }
}