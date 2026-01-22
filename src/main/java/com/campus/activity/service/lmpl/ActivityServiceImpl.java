package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.service.ActivityService;
import com.campus.activity.utils.SecurityUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

// 活动业务服务实现类
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    // 注入活动Mapper
    private final ActivityMapper activityMapper;

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 按分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        // 关键词模糊查标题/描述
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(Activity::getTitle, keyword)
                    .or()
                    .like(Activity::getDescription, keyword);
        }

        // 指定状态则筛选
        if (status != null) {
            wrapper.eq(Activity::getStatus, status);
        }

        // 按创建时间降序
        wrapper.orderByDesc(Activity::getCreateTime);

        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Activity getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setViewCount(activity.getViewCount() + 1); // 浏览量自增
            activityMapper.updateById(activity);
        }
        return activity;
    }

    @Override
    public void createActivity(Activity activity) {
        // 获取当前登录用户
        Long currentUserId = SecurityUtils.getCurrentUserId();
        String currentUsername = SecurityUtils.getCurrentUsername();

        if (currentUserId == null) {
            throw new RuntimeException("用户未登录或登录信息已失效");
        }

        // 填充默认值
        activity.setOrganizerId(currentUserId);
        activity.setOrganizerName(currentUsername);
        activity.setStatus(1); // 待审核
        activity.setAuditStatus(0); // 待审核
        activity.setCurrentParticipants(0);
        activity.setViewCount(0);
        activity.setLikeCount(0);
        if (activity.getScore() == null) {
            activity.setScore(0);
        }
        activityMapper.insert(activity);
    }

    @Override
    public void updateActivity(Activity activity) {
        activityMapper.updateById(activity);
    }


    @Override
    public void deleteActivity(Long id) {
        activityMapper.deleteById(id);
    }

    @Override
    public void auditActivity(Long id, Integer auditStatus, String auditRemark) {
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            activity.setAuditStatus(auditStatus);
            activity.setAuditRemark(auditRemark);
            if (auditStatus == 1) { // 审核活动通过则设为已发布
                activity.setStatus(2);
            }
            activityMapper.updateById(activity);
        }
    }
}