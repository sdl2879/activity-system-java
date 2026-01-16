package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActivityService {
    
    private final ActivityMapper activityMapper;
    
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Activity::getTitle, keyword)
                   .or()
                   .like(Activity::getDescription, keyword);
        }
        
        // 如果指定了status参数，则按指定状态查询；否则查询所有状态
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }
        
        wrapper.orderByDesc(Activity::getCreateTime);
        
        return activityMapper.selectPage(page, wrapper);
    }
    
    public Activity getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setViewCount(activity.getViewCount() + 1);
            activityMapper.updateById(activity);
        }
        return activity;
    }
    
    public void createActivity(Activity activity) {
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();
        
        if (currentUserId == null) {
            throw new RuntimeException("用户未登录或登录信息已失效");
        }
        
        activity.setOrganizerId(currentUserId);
        activity.setOrganizerName(currentUsername);
        activity.setStatus(1);
        activity.setAuditStatus(0);
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        activity.setLikeCount(0);
        if (activity.getScore() == null) {
            activity.setScore(0);
        }
        activityMapper.insert(activity);
    }
    
    public void updateActivity(Activity activity) {
        activityMapper.updateById(activity);
    }
    
    public void deleteActivity(Long id) {
        activityMapper.deleteById(id);
    }
    
    public void auditActivity(Long id, Integer auditStatus, String auditRemark) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setAuditStatus(auditStatus);
            activity.setAuditRemark(auditRemark);
            if (auditStatus == 1) {
                activity.setStatus(2);
            }
            activityMapper.updateById(activity);
        }
    }
}
