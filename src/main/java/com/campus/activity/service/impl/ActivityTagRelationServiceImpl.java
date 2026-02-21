package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.entity.ActivityTagRelation;
import com.campus.activity.mapper.ActivityTagMapper;
import com.campus.activity.mapper.ActivityTagRelationMapper;
import com.campus.activity.service.ActivityTagRelationService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityTagRelationServiceImpl implements ActivityTagRelationService {

    private final ActivityTagRelationMapper relationMapper;
    private final ActivityTagMapper activityTagMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean bindTagsToActivity(Long activityId, List<Long> tagIds) {
        if (activityId == null || activityId <= 0) {
            throw new RuntimeException("活动ID无效");
        }
        if (tagIds == null || tagIds.isEmpty()) {
            return true;
        }

        // 过滤重复ID
        List<Long> uniqueTagIds = tagIds.stream().distinct().collect(Collectors.toList());

        for (Long tagId : uniqueTagIds) {
            // 校验标签是否存在且是标签类型（不是分类）
            ActivityTag tag = activityTagMapper.selectById(tagId);
            if (tag == null || !tag.isTag()) {
                continue; // 跳过无效标签
            }

            // 建立关联（防重）
            QueryWrapper<ActivityTagRelation> relQuery = new QueryWrapper<>();
            relQuery.eq("activity_id", activityId).eq("tag_id", tagId);
            if (relationMapper.selectCount(relQuery) == 0) {
                ActivityTagRelation relation = new ActivityTagRelation();
                relation.setActivityId(activityId);
                relation.setTagId(tagId);
                relation.setCreateTime(LocalDateTime.now());
                relationMapper.insert(relation);

                // 增加使用次数
                incrementTagUsage(tagId);
            }
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean unbindTag(Long activityId, Long tagId) {
        if (activityId == null || tagId == null) {
            return false;
        }

        // 删除关联记录
        QueryWrapper<ActivityTagRelation> delQuery = new QueryWrapper<>();
        delQuery.eq("activity_id", activityId).eq("tag_id", tagId);
        int deleted = relationMapper.delete(delQuery);

        if (deleted > 0) {
            // 减少使用计数
            decrementTagUsage(tagId);
            return true;
        }
        return false;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateActivityTags(Long activityId, List<Long> newTagIds) {
        if (activityId == null) {
            throw new RuntimeException("活动ID无效");
        }

        // 1. 查询现有标签
        QueryWrapper<ActivityTagRelation> existQuery = new QueryWrapper<>();
        existQuery.eq("activity_id", activityId);
        List<ActivityTagRelation> existRelations = relationMapper.selectList(existQuery);
        List<Long> existTagIds = existRelations.stream()
                .map(ActivityTagRelation::getTagId)
                .collect(Collectors.toList());

        // 2. 计算差异
        List<Long> toAdd = newTagIds.stream()
                .filter(id -> !existTagIds.contains(id))
                .collect(Collectors.toList());
        List<Long> toRemove = existTagIds.stream()
                .filter(id -> !newTagIds.contains(id))
                .collect(Collectors.toList());

        // 3. 删除旧关联
        for (Long tagId : toRemove) {
            unbindTag(activityId, tagId);
        }

        // 4. 添加新关联
        if (!toAdd.isEmpty()) {
            bindTagsToActivity(activityId, toAdd);
        }

        return true;
    }

    @Override
    public List<Map<String, Object>> getTagDetailsByActivityId(Long activityId) {
        List<Map<String, Object>> result = new ArrayList<>();
        if (activityId == null) {
            return result;
        }

        // 查询关联
        QueryWrapper<ActivityTagRelation> relQuery = new QueryWrapper<>();
        relQuery.eq("activity_id", activityId);
        List<ActivityTagRelation> relations = relationMapper.selectList(relQuery);

        if (relations.isEmpty()) {
            return result;
        }

        List<Long> tagIds = relations.stream()
                .map(ActivityTagRelation::getTagId)
                .collect(Collectors.toList());

        // 查询标签详情（带分类信息）
        List<ActivityTag> tags = activityTagMapper.selectBatchIds(tagIds);

        for (ActivityTag tag : tags) {
            if (!tag.isTag()) continue; // 只返回标签，不返回分类

            Map<String, Object> map = new HashMap<>();
            map.put("id", tag.getId());
            map.put("name", tag.getName());
            map.put("color", tag.getColor());
            map.put("icon", tag.getIcon());
            map.put("category", tag.getCategory());

            // 查询分类信息
            if (tag.getParentId() != null) {
                ActivityTag category = activityTagMapper.selectById(tag.getParentId());
                if (category != null) {
                    map.put("categoryId", category.getId());
                    map.put("categoryColor", category.getColor());
                }
            }

            result.add(map);
        }

        return result;
    }

    @Override
    public List<Map<String, Object>> getHotTags(int limit) {
        List<Map<String, Object>> result = new ArrayList<>();

        // 只查标签，按使用次数排序
        QueryWrapper<ActivityTag> query = new QueryWrapper<>();
        query.eq("tag_type", ActivityTag.TYPE_TAG)
                .eq("status", 1)
                .orderByDesc("usage_count")
                .last("LIMIT " + limit);

        List<ActivityTag> tags = activityTagMapper.selectList(query);

        for (ActivityTag tag : tags) {
            Map<String, Object> map = new HashMap<>();
            map.put("id", tag.getId());
            map.put("name", tag.getName());
            map.put("color", tag.getColor());
            map.put("category", tag.getCategory());
            map.put("usageCount", tag.getUsageCount());
            result.add(map);
        }

        return result;
    }

    // ==================== 私有方法 ====================

    private void incrementTagUsage(Long tagId) {
        UpdateWrapper<ActivityTag> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", tagId);
        updateWrapper.setSql("usage_count = usage_count + 1");
        activityTagMapper.update(null, updateWrapper);
    }

    private void decrementTagUsage(Long tagId) {
        UpdateWrapper<ActivityTag> updateWrapper = new UpdateWrapper<>();
        updateWrapper.eq("id", tagId);
        updateWrapper.setSql("usage_count = CASE WHEN usage_count > 0 THEN usage_count - 1 ELSE 0 END");
        activityTagMapper.update(null, updateWrapper);
    }
}