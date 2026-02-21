package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import java.util.List;

/**
 * 活动服务接口
 */
public interface ActivityService {

    /**
     * 分页查询活动列表 (基础版)
     */
    Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status);

    /**
     * 分页查询活动列表 (带范围控制)
     * @param scopeType 0:全校, 1:学院, 2:专业, 3:班级
     * @param targetCollegeId 目标学院ID
     */
    Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword,
                                   Integer status, Integer scopeType, Long targetCollegeId);

    /**
     * 【修改】分页查询活动列表 (完整版)
     * @param scopeType 0:全校, 1:学院, 2:专业, 3:班级
     * @param targetCollegeId 目标学院ID
     * @param targetMajorId 目标专业ID 【新增】
     * @param targetClassId 目标班级ID 【新增】
     */
    Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword,
                                   Integer status, Integer scopeType, Long targetCollegeId,
                                   Long targetMajorId, Long targetClassId, List<Long> tagIds);

    /**
     * 查询指定学院的活动列表
     */
    Page<Activity> getActivityByCollege(Long collegeId, int pageNum, int pageSize);

    /**
     * 查询待审核的活动列表
     */
    Page<Activity> getPendingAuditActivities(int pageNum, int pageSize);

    /**
     * 根据ID获取活动详情
     */
    Activity getActivityById(Long id);

    void createActivity(Activity activity);

    void updateActivity(Activity activity);

    void deleteActivity(Long id);

    void auditActivity(Long id, Integer auditStatus, String auditRemark);

    List<String> getActivityTags(Long id);

    void updateActivityTags(Long id, List<Long> tagIds);

    // ==================== AI智能推荐专用方法（新增）====================

    /** 统计用户已完成的活动数量（registration表status=1） */
    int countUserCompletedActivities(Long userId);

    /** 获取用户参与过的活动分类列表 */
    List<String> getUserParticipatedCategories(Long userId);

    /** 从user_behavior表获取用户搜索/浏览的分类偏好 */
    List<String> getUserBehaviorCategories(Long userId);

    /** 获取用户已参与的活动ID列表（用于排除已参与） */
    List<Long> getUserParticipatedActivityIds(Long userId);

    /** 新用户推荐：查询热门活动 */
    List<Activity> findHotActivitiesForNewUser(String category, int limit);

    /** 学分预警推荐：查询高学分活动（≥3分优先，排除已参与） */
    List<Activity> findHighScoreActivitiesForUrgent(List<Long> excludeIds, int neededScore, String category, int limit);

    /** 个性化推荐：按分类查询活动（排除已参与） */
    List<Activity> findPersonalizedActivities(String category, List<Long> excludeIds, int limit);

    /** 即将开始的活动（未来7天内开始） */
    List<Activity> findUpcomingActivities(int limit);

    /**
     * 【新增】查找毕业生高学分活动（3分及以上）
     * @param excludeIds 已参与的活动ID列表（排除）
     * @param minScore 最小学分（毕业生固定为3）
     * @param category 分类筛选（可选）
     * @param limit 限制条数
     * @return 高学分活动列表
     */
    List<Activity> findHighScoreActivitiesForGraduate(List<Long> excludeIds, int minScore, String category, int limit);
}