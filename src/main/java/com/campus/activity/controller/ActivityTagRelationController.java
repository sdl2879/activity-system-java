package com.campus.activity.controller;

import com.campus.activity.service.ActivityTagRelationService;
import com.campus.activity.common.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 活动 - 标签关联管理 Controller
 */
@RestController
@RequestMapping("/api/activity-tags")
@RequiredArgsConstructor
public class ActivityTagRelationController {

    private final ActivityTagRelationService relationService;

    /**
     * 【核心接口】给活动绑定标签（传标签ID列表）
     *
     * @param activityId 活动ID
     * @param tagIds 标签ID列表 [22, 28]
     */
    @PostMapping("/bind/{activityId}")
    public Result<Boolean> bindTags(@PathVariable Long activityId, @RequestBody List<Long> tagIds) {
        if (activityId == null || activityId <= 0) {
            return Result.error("活动ID无效");
        }
        if (tagIds == null || tagIds.isEmpty()) {
            return Result.error("标签ID列表不能为空");
        }

        boolean success = relationService.bindTagsToActivity(activityId, tagIds);
        return success ? Result.success(true) : Result.error("绑定失败");
    }

    /**
     * 解除活动与标签的关联
     */
    @DeleteMapping("/unbind/{activityId}/{tagId}")
    public Result<Boolean> unbindTag(@PathVariable Long activityId, @PathVariable Long tagId) {
        boolean success = relationService.unbindTag(activityId, tagId);
        return success ? Result.success(true) : Result.error("解绑失败");
    }

    /**
     * 查询活动已绑定的标签详情（带分类信息）
     */
    @GetMapping("/list/{activityId}")
    public Result<List<Map<String, Object>>> getTagsByActivity(@PathVariable Long activityId) {
        List<Map<String, Object>> tags = relationService.getTagDetailsByActivityId(activityId);
        return Result.success(tags);
    }

    /**
     * 批量更新活动的标签（全量替换）
     */
    @PutMapping("/update/{activityId}")
    public Result<Boolean> updateActivityTags(@PathVariable Long activityId, @RequestBody List<Long> tagIds) {
        boolean success = relationService.updateActivityTags(activityId, tagIds);
        return success ? Result.success(true) : Result.error("更新失败");
    }
}