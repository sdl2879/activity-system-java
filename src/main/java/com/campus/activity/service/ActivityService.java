package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;

/**
 * 活动业务服务接口
 */
public interface ActivityService {


    /**
     * 分页查询活动列表（多条件筛选）
     */
    Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status);

    /**
     * 根据ID查询活动（浏览量+1）
     */
    Activity getActivityById(Long id);

    /**
     * 创建活动（自动填充创建人、初始状态）
     */
    void createActivity(Activity activity);

    /**
     * 更新活动信息
     */
    void updateActivity(Activity activity);

    /**
     * 删除活动
     */
    void deleteActivity(Long id);

    /**
     * 审核活动（更新审核活动状态/备注，通过则发布）
     */
    void auditActivity(Long id, Integer auditStatus, String auditRemark);
}