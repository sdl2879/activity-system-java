package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.entity.College;
import com.campus.activity.entity.Registration;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.ActivityTagMapper;
import com.campus.activity.mapper.CollegeMapper;
import com.campus.activity.mapper.RegistrationMapper;
import com.campus.activity.service.ActivityService;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements ActivityService {

    private final ActivityMapper activityMapper;
    private final ActivityTagMapper activityTagMapper;
    private final CollegeMapper collegeMapper;
    private final RegistrationMapper registrationMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();

    // ================= 基础查询方法 (重载) =================

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword, Integer status) {
        return getActivityList(pageNum, pageSize, category, keyword, status, null, null, null, null, null);
    }

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword,
                                          Integer status, Integer scopeType, Long targetCollegeId) {
        return getActivityList(pageNum, pageSize, category, keyword, status, scopeType, targetCollegeId, null, null, null);
    }

    // ================= 【核心】完整版活动列表查询 =================

    @Override
    public Page<Activity> getActivityList(int pageNum, int pageSize, String category, String keyword,
                                          Integer status, Integer scopeType, Long targetCollegeId,
                                          Long targetMajorId, Long targetClassId, List<Long> tagIds) {

        log.info(">>> 【Service】进入查询：category={}, status={}, scopeType={}", category, status, scopeType);

        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 1. 基础筛选
        if (StringUtils.hasText(category)) {
            wrapper.eq(Activity::getCategory, category);
            log.info(">>> 【Service】添加分类筛选：category={}", category);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Activity::getTitle, keyword)
                    .or().like(Activity::getLocation, keyword));
        }

        // 【修复】状态筛选逻辑 - 强化版
        if (status != null) {
            if (status >= 0 && status <= 5) {
                wrapper.eq(Activity::getStatus, status);
                log.info(">>> 【Service】指定状态筛选：status={}", status);
            } else {
                log.warn(">>> 【Service】无效的 status 值：{}", status);
            }
        } else {
            log.info(">>> 【Service】未指定status，查询所有状态的活动 (适用于管理端)");
        }

        // 2. 范围筛选逻辑
        if (scopeType != null) {
            switch (scopeType) {
                case 0:
                    log.info(">>> 【Service】scopeType=0，不限制范围，查询所有活动");
                    break;
                case 1:
                    if (targetCollegeId != null) {
                        wrapper.eq(Activity::getTargetCollegeId, targetCollegeId)
                                .isNull(Activity::getTargetMajorId);
                        log.info(">>> 【Service】scopeType=1，筛选学院：{}", targetCollegeId);
                    }
                    break;
                case 2:
                    if (targetCollegeId != null) wrapper.eq(Activity::getTargetCollegeId, targetCollegeId);
                    if (targetMajorId != null) {
                        wrapper.eq(Activity::getTargetMajorId, targetMajorId)
                                .isNull(Activity::getTargetClassId);
                    }
                    break;
                case 3:
                    if (targetCollegeId != null) wrapper.eq(Activity::getTargetCollegeId, targetCollegeId);
                    if (targetMajorId != null) wrapper.eq(Activity::getTargetMajorId, targetMajorId);
                    if (targetClassId != null) wrapper.eq(Activity::getTargetClassId, targetClassId);
                    break;
                default:
                    log.warn("未知的 scopeType: {}", scopeType);
            }
        } else {
            log.info(">>> 【Service】未指定scopeType，按ID模糊匹配");
            wrapper.eq(targetCollegeId != null, Activity::getTargetCollegeId, targetCollegeId)
                    .eq(targetMajorId != null, Activity::getTargetMajorId, targetMajorId)
                    .eq(targetClassId != null, Activity::getTargetClassId, targetClassId);
        }

        wrapper.orderByDesc(Activity::getStartTime);

        log.info(">>> 【Service】执行SQL查询...");
        Page<Activity> resultPage = activityMapper.selectPage(page, wrapper);
        List<Activity> records = resultPage.getRecords();

        log.info(">>> 【Service】查询完成：total={}, records={}", resultPage.getTotal(), records.size());

        if (!CollectionUtils.isEmpty(records)) {
            fillRelationData(records);

            // 3. 标签 ID 内存过滤
            if (!CollectionUtils.isEmpty(tagIds)) {
                List<Activity> filteredRecords = new ArrayList<>();
                for (Activity act : records) {
                    if (act.getTags() == null || act.getTags().isEmpty()) continue;
                    try {
                        List<Long> actTagIds = objectMapper.readValue(act.getTags(), new TypeReference<List<Long>>(){});
                        if (CollectionUtils.isEmpty(actTagIds)) continue;
                        for (Long qId : tagIds) {
                            if (actTagIds.contains(qId)) {
                                filteredRecords.add(act);
                                break;
                            }
                        }
                    } catch (Exception e) {
                        // 解析失败，跳过
                    }
                }
                resultPage.setRecords(filteredRecords);
                resultPage.setTotal((long) filteredRecords.size());
            }
        }

        return resultPage;
    }

    // ================= 其他业务方法 =================

    @Override
    public Page<Activity> getActivityByCollege(Long collegeId, int pageNum, int pageSize) {
        if (collegeId == null) return new Page<>(pageNum, pageSize);
        return getActivityList(pageNum, pageSize, null, null, null, 1, collegeId, null, null, null);
    }

    @Override
    public Page<Activity> getPendingAuditActivities(int pageNum, int pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Activity::getAuditStatus, 0);
        wrapper.orderByDesc(Activity::getCreateTime);

        Page<Activity> resultPage = activityMapper.selectPage(page, wrapper);
        List<Activity> records = resultPage.getRecords();

        if (!CollectionUtils.isEmpty(records)) {
            fillRelationData(records);
        }
        return resultPage;
    }

    @Override
    public Activity getActivityById(Long id) {
        if (id == null) return null;
        Activity activity = activityMapper.selectById(id);
        if (activity != null) {
            fillRelationData(Collections.singletonList(activity));
        }
        return activity;
    }

    @Override
    @Transactional
    public void createActivity(Activity activity) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getPrincipal())) {
            throw new RuntimeException("用户未登录");
        }

        Object principal = authentication.getPrincipal();
        Long organizerId;
        String organizerName;

        if (principal instanceof User) {
            User user = (User) principal;
            organizerId = user.getId();
            organizerName = StringUtils.hasText(user.getNickname()) ? user.getNickname() : user.getUsername();
        } else if (principal instanceof String) {
            organizerName = (String) principal;
            try {
                organizerId = Long.parseLong(organizerName);
            } catch (NumberFormatException e) {
                throw new RuntimeException("无法解析用户ID");
            }
        } else {
            throw new RuntimeException("未知用户类型");
        }

        activity.setOrganizerId(organizerId);
        activity.setOrganizerName(organizerName);
        activity.setAuditStatus(0);
        activity.setStatus(1);

        if (activity.getCurrentParticipants() == null) activity.setCurrentParticipants(0);
        if (activity.getViewCount() == null) activity.setViewCount(0);
        if (activity.getLikeCount() == null) activity.setLikeCount(0);
        if (activity.getCreateTime() == null) activity.setCreateTime(LocalDateTime.now());

        if (!StringUtils.hasText(activity.getTags()) || "null".equals(activity.getTags())) {
            activity.setTags("[]");
        }

        if (activity.getScopeType() == null) {
            if (activity.getTargetClassId() != null) activity.setScopeType(3);
            else if (activity.getTargetMajorId() != null) activity.setScopeType(2);
            else if (activity.getTargetCollegeId() != null) activity.setScopeType(1);
            else activity.setScopeType(0);
        }

        activityMapper.insert(activity);
        log.info("活动创建成功：id={}, title={}", activity.getId(), activity.getTitle());
    }

    @Override
    @Transactional
    public void updateActivity(Activity newActivity) {
        if (newActivity.getId() == null) throw new RuntimeException("活动ID不能为空");

        Activity oldActivity = activityMapper.selectById(newActivity.getId());
        if (oldActivity == null) throw new RuntimeException("活动不存在");

        if (oldActivity.getAuditStatus() == 1 || oldActivity.getAuditStatus() == 2) {
            oldActivity.setAuditStatus(0);
            oldActivity.setStatus(1);
            oldActivity.setAuditRemark(null);
            log.info("活动修改，重置审核状态：id={}", oldActivity.getId());
        }

        org.springframework.beans.BeanUtils.copyProperties(
                newActivity,
                oldActivity,
                "id", "organizerId", "organizerName", "createTime",
                "currentParticipants", "viewCount", "likeCount",
                "auditStatus", "status", "auditRemark"
        );

        activityMapper.updateById(oldActivity);
    }

    @Override
    @Transactional
    public void auditActivity(Long id, Integer auditStatus, String auditRemark) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) throw new RuntimeException("活动不存在");

        activity.setAuditStatus(auditStatus);

        if (auditStatus == 1) {
            activity.setStatus(2);
            activity.setAuditRemark(null);
            log.info("活动审核通过：id={}", id);
        } else if (auditStatus == 2) {
            activity.setStatus(0);
            activity.setAuditRemark(auditRemark);
            log.info("活动审核拒绝：id={}, reason={}", id, auditRemark);
        } else {
            throw new RuntimeException("无效审核状态，只能是 1(通过) 或 2(拒绝)");
        }

        if (activityMapper.updateById(activity) == 0) {
            throw new RuntimeException("审核更新失败");
        }
    }

    @Override
    public void deleteActivity(Long id) {
        activityMapper.deleteById(id);
    }

    @Override
    @Transactional(readOnly = true)
    public List<String> getActivityTags(Long activityId) {
        if (activityId == null) return new ArrayList<>();
        Activity activity = activityMapper.selectById(activityId);
        if (activity == null || !StringUtils.hasText(activity.getTags()) || "[]".equals(activity.getTags())) {
            return new ArrayList<>();
        }
        try {
            List<Long> tagIds = objectMapper.readValue(activity.getTags(), new TypeReference<List<Long>>() {});
            if (CollectionUtils.isEmpty(tagIds)) return new ArrayList<>();

            List<ActivityTag> tags = activityTagMapper.selectBatchIds(tagIds);
            List<String> result = new ArrayList<>();
            for (ActivityTag tag : tags) {
                if (tag.getName() != null) {
                    result.add(tag.getName());
                }
            }
            return result;
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    @Override
    @Transactional
    public void updateActivityTags(Long id, List<Long> tagIds) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) throw new RuntimeException("活动不存在");
        try {
            activity.setTags(CollectionUtils.isEmpty(tagIds) ? "[]" : objectMapper.writeValueAsString(tagIds));
            activityMapper.updateById(activity);
        } catch (Exception e) {
            throw new RuntimeException("更新标签失败", e);
        }
    }

    // ================= 【关键】数据填充辅助方法 =================

    private void fillRelationData(List<Activity> activities) {
        if (CollectionUtils.isEmpty(activities)) return;

        // 1. 填充学院名称
        Set<Long> collegeIds = new HashSet<>();
        for (Activity act : activities) {
            if (act.getTargetCollegeId() != null) {
                collegeIds.add(act.getTargetCollegeId());
            }
        }

        Map<Long, String> collegeNameMap = new HashMap<>();
        if (!collegeIds.isEmpty()) {
            List<College> colleges = collegeMapper.selectBatchIds(collegeIds);
            for (College college : colleges) {
                collegeNameMap.put(college.getId(), college.getCollegeName());
            }
        }

        // 2. 填充标签信息
        Set<Long> allTagIds = new HashSet<>();
        Map<Long, List<Long>> activityTagIdsMap = new HashMap<>();

        for (Activity act : activities) {
            if (StringUtils.hasText(act.getTags()) && !"[]".equals(act.getTags())) {
                try {
                    List<Long> ids = objectMapper.readValue(act.getTags(), new TypeReference<List<Long>>() {});
                    if (!CollectionUtils.isEmpty(ids)) {
                        activityTagIdsMap.put(act.getId(), ids);
                        allTagIds.addAll(ids);
                    }
                } catch (Exception e) {
                    log.warn("解析标签失败：{}", act.getId());
                }
            }
        }

        Map<Long, ActivityTag> tagMap = new HashMap<>();
        if (!allTagIds.isEmpty()) {
            List<ActivityTag> tags = activityTagMapper.selectBatchIds(allTagIds);
            for (ActivityTag tag : tags) {
                tagMap.put(tag.getId(), tag);
            }
        }

        // 3. 统计报名人数
        List<Long> activityIds = new ArrayList<>();
        for (Activity act : activities) {
            activityIds.add(act.getId());
        }

        Map<Long, Long> countMap = new HashMap<>();
        if (!activityIds.isEmpty()) {
            List<Registration> registrations = registrationMapper.selectList(
                    new LambdaQueryWrapper<Registration>()
                            .in(Registration::getActivityId, activityIds)
                            .ne(Registration::getStatus, 2)
            );
            for (Registration reg : registrations) {
                Long actId = reg.getActivityId();
                countMap.put(actId, countMap.getOrDefault(actId, 0L) + 1);
            }
        }

        // 4. 执行赋值
        for (Activity act : activities) {
            act.setCollegeName(collegeNameMap.get(act.getTargetCollegeId()));

            List<Long> tagIds = activityTagIdsMap.get(act.getId());
            if (tagIds != null && !tagIds.isEmpty()) {
                List<String> names = new ArrayList<>();
                String firstColor = null;
                for (Long tid : tagIds) {
                    ActivityTag tag = tagMap.get(tid);
                    if (tag != null) {
                        names.add(tag.getName());
                        if (firstColor == null) firstColor = tag.getColor();
                    }
                }
                act.setTagNameList(names);
                act.setTagColor(firstColor);
            } else {
                act.setTagNameList(new ArrayList<>());
            }

            long currentCount = countMap.getOrDefault(act.getId(), 0L);
            act.setCurrentParticipants((int) currentCount);

            Integer max = act.getMaxParticipants();
            act.setIsFull(max != null && max > 0 && currentCount >= max);
        }
    }

    // ==================== AI智能推荐实现（新增）====================

    @Override
    public int countUserCompletedActivities(Long userId) {
        return activityMapper.countUserCompletedRegistrations(userId);
    }

    @Override
    public List<String> getUserParticipatedCategories(Long userId) {
        List<String> categories = activityMapper.selectUserParticipatedCategories(userId);
        return categories != null ? categories : Collections.emptyList();
    }

    @Override
    public List<String> getUserBehaviorCategories(Long userId) {
        List<String> categories = activityMapper.selectUserBehaviorCategories(userId, 30);
        return categories != null ? categories : Collections.emptyList();
    }

    @Override
    public List<Long> getUserParticipatedActivityIds(Long userId) {
        List<Long> ids = activityMapper.selectUserParticipatedActivityIds(userId);
        return ids != null ? ids : Collections.emptyList();
    }

    @Override
    public List<Activity> findHotActivitiesForNewUser(String category, int limit) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Activity::getStatus, 2);
        wrapper.eq(Activity::getAuditStatus, 1);
        wrapper.apply("max_participants > current_participants");

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        wrapper.orderByDesc(Activity::getCurrentParticipants)
                .orderByDesc(Activity::getScore);

        wrapper.last("LIMIT " + limit);

        List<Activity> list = activityMapper.selectList(wrapper);
        fillRelationData(list);
        return list;
    }

    @Override
    public List<Activity> findHighScoreActivitiesForUrgent(List<Long> excludeIds, int neededScore, String category, int limit) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Activity::getStatus, 2);
        wrapper.eq(Activity::getAuditStatus, 1);

        if (neededScore <= 5) {
            wrapper.ge(Activity::getScore, 2);
        } else {
            wrapper.ge(Activity::getScore, 3);
        }

        if (excludeIds != null && !excludeIds.isEmpty()) {
            wrapper.notIn(Activity::getId, excludeIds);
        }

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        wrapper.orderByDesc(Activity::getScore)
                .orderByAsc(Activity::getStartTime);

        wrapper.last("LIMIT " + limit);

        List<Activity> activities = activityMapper.selectList(wrapper);

        if (activities.size() < limit && neededScore > 5) {
            LambdaQueryWrapper<Activity> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(Activity::getStatus, 2);
            wrapper2.eq(Activity::getAuditStatus, 1);
            wrapper2.ge(Activity::getScore, 2);

            List<Long> excludeAll = new ArrayList<>();
            if (excludeIds != null) {
                excludeAll.addAll(excludeIds);
            }
            for (int i = 0; i < activities.size(); i++) {
                Activity a = activities.get(i);
                excludeAll.add(a.getId());
            }

            if (!excludeAll.isEmpty()) {
                wrapper2.notIn(Activity::getId, excludeAll);
            }

            if (category != null && !category.isEmpty()) {
                wrapper2.eq(Activity::getCategory, category);
            }

            wrapper2.orderByDesc(Activity::getScore).orderByAsc(Activity::getStartTime);
            wrapper2.last("LIMIT " + (limit - activities.size()));

            activities.addAll(activityMapper.selectList(wrapper2));
        }

        fillRelationData(activities);
        return activities;
    }

    @Override
    public List<Activity> findPersonalizedActivities(String category, List<Long> excludeIds, int limit) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Activity::getStatus, 2);
        wrapper.eq(Activity::getAuditStatus, 1);

        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        if (excludeIds != null && !excludeIds.isEmpty()) {
            wrapper.notIn(Activity::getId, excludeIds);
        }

        wrapper.orderByDesc(Activity::getScore)
                .orderByDesc(Activity::getCurrentParticipants);

        wrapper.last("LIMIT " + limit);

        List<Activity> activities = activityMapper.selectList(wrapper);

        if (activities.size() < limit) {
            LambdaQueryWrapper<Activity> wrapper2 = new LambdaQueryWrapper<>();
            wrapper2.eq(Activity::getStatus, 2);
            wrapper2.eq(Activity::getAuditStatus, 1);

            List<Long> existingIds = new ArrayList<>();
            for (int i = 0; i < activities.size(); i++) {
                Activity a = activities.get(i);
                existingIds.add(a.getId());
            }
            if (excludeIds != null) {
                existingIds.addAll(excludeIds);
            }
            if (!existingIds.isEmpty()) {
                wrapper2.notIn(Activity::getId, existingIds);
            }

            wrapper2.orderByDesc(Activity::getCurrentParticipants);
            wrapper2.last("LIMIT " + (limit - activities.size()));

            activities.addAll(activityMapper.selectList(wrapper2));
        }

        fillRelationData(activities);
        return activities;
    }

    @Override
    public List<Activity> findUpcomingActivities(int limit) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        wrapper.eq(Activity::getStatus, 2);
        wrapper.eq(Activity::getAuditStatus, 1);

        wrapper.gt(Activity::getStartTime, LocalDateTime.now());
        wrapper.lt(Activity::getStartTime, LocalDateTime.now().plusDays(7));

        wrapper.apply("max_participants > current_participants");

        wrapper.orderByAsc(Activity::getStartTime);
        wrapper.last("LIMIT " + limit);

        List<Activity> list = activityMapper.selectList(wrapper);
        fillRelationData(list);
        return list;
    }

    /**
     * 【新增】查找毕业生高学分活动（3分及以上）
     * 优先推荐3分及以上的活动，按学分降序排列
     */
    @Override
    public List<Activity> findHighScoreActivitiesForGraduate(List<Long> excludeIds, int minScore, String category, int limit) {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 状态：已发布
        wrapper.eq(Activity::getStatus, 2);
        wrapper.eq(Activity::getAuditStatus, 1);

        // 最小学分要求（毕业生固定为3）
        wrapper.ge(Activity::getScore, minScore);

        // 排除已参与的活动
        if (excludeIds != null && !excludeIds.isEmpty()) {
            wrapper.notIn(Activity::getId, excludeIds);
        }

        // 分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(Activity::getCategory, category);
        }

        // 按学分降序排列（优先高分）
        wrapper.orderByDesc(Activity::getScore);

        // 限制条数
        wrapper.last("LIMIT " + limit);

        List<Activity> activities = activityMapper.selectList(wrapper);
        fillRelationData(activities);
        return activities;
    }
}