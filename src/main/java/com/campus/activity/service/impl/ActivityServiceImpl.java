package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.service.ActivityService;
import com.campus.activity.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {
    private final ActivityMapper activityMapper;

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status) {
        return getActivityList(pageNum, pageSize, category, keyword, status, null, null, null);
    }

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status, Integer scope, Long collegeId) {
        return getActivityList(pageNum, pageSize, category, keyword, status, scope, collegeId, null);
    }

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status, Integer scope, Long collegeId, List<Long> tagIds) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        if (category != null && !category.trim().isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.and(w -> w.like(Activity::getTitle, keyword).or().like(Activity::getDescription, keyword));
        }
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        if (scope != null) {
            if (scope == 0) wrapper.isNull(Activity::getCollegeId);
            else if (scope == 1) wrapper.isNotNull(Activity::getCollegeId);
        }
        if (collegeId != null) {
            wrapper.eq(Activity::getCollegeId, collegeId);
        }
        if (tagIds != null && !tagIds.isEmpty()) {
            wrapper.and(w -> {
                for (Long tagId : tagIds) {
                    w.or().like(Activity::getTags, "\"" + tagId + "\"");
                }
            });
        }

        wrapper.orderByDesc(Activity::getCreateTime);
        // 使用 MP 标准方法
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<Activity> getActivityByCollege(Long collegeId, int pageNum, int pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getCollegeId, collegeId);
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<Activity> getPendingAuditActivities(int pageNum, int pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getAuditStatus, 0);
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Activity getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setViewCount(activity.getViewCount() != null ? activity.getViewCount() + 1 : 1);
            activityMapper.updateById(activity);
        }
        return activity;
    }

    @Override
    @Transactional
    public void createActivity(Activity activity) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();
        if (currentUserId == null) throw new RuntimeException("用户未登录");

        activity.setOrganizerId(currentUserId);
        activity.setOrganizerName(currentUsername);
        if (activity.getStatus() == null) activity.setStatus(1);
        if (activity.getAuditStatus() == null) activity.setAuditStatus(0);
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        activity.setLikeCount(0);
        if (activity.getScore() == null) activity.setScore(0);
        if (activity.getTags() == null) activity.setTags("[]");

        activityMapper.insert(activity);
    }

    @Override
    public void updateActivity(Activity activity) {
        if (activity.getTags() == null) {
            Activity old = activityMapper.selectById(activity.getId());
            if (old != null) activity.setTags(old.getTags());
        }
        activityMapper.updateById(activity);
    }

    @Override
    public void deleteActivity(Long id) {
        activityMapper.deleteById(id);
    }

    @Override
    @Transactional
    public void auditActivity(Long id, Integer auditStatus, String auditRemark) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setAuditStatus(auditStatus);
            activity.setAuditRemark(auditRemark);
            if (auditStatus == 1) activity.setStatus(2);
            else if (auditStatus == 2) activity.setStatus(5);
            activityMapper.updateById(activity);
        }
    }

    @Override
    public List<String> getActivityTags(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null && activity.getTags() != null) {
            return parseTagsJson(activity.getTags());
        }
        return new ArrayList<>();
    }

    @Override
    public void updateActivityTags(Long id, List<Long> tagIds) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setTags(tagIds != null ? tagIds.toString() : "[]");
            activityMapper.updateById(activity);
        }
    }

    private List<String> parseTagsJson(String tagsStr) {
        List<String> tags = new ArrayList<>();
        if (tagsStr == null || tagsStr.isEmpty()) return tags;
        try {
            if (tagsStr.startsWith("[") && tagsStr.endsWith("]")) {
                String content = tagsStr.substring(1, tagsStr.length() - 1);
                if (content.isEmpty()) return tags;
                for (String tag : content.split(",")) {
                    String clean = tag.trim().replace("\"", "");
                    if (!clean.isEmpty()) tags.add(clean);
                }
            }
        } catch (Exception e) { e.printStackTrace(); }
        return tags;
    }
}