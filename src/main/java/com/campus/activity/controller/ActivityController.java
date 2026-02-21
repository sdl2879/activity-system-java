package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.College;
import com.campus.activity.service.ActivityService;
import com.campus.activity.service.CollegeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Slf4j
@RestController
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;
    private final CollegeService collegeService;

    @GetMapping("/categories")
    public Result<List<String>> getCategories() {
        return Result.success(Arrays.asList("学术", "文体", "志愿", "社团", "竞赛", "讲座"));
    }

    @GetMapping("/scopes")
    public Result<List<Map<String, Object>>> getScopes() {
        List<Map<String, Object>> scopes = new ArrayList<>();
        Map<String, Object> allScope = new HashMap<>();
        allScope.put("value", 0);
        allScope.put("label", "全校");
        allScope.put("scopeType", 0);
        scopes.add(allScope);

        try {
            List<College> colleges = collegeService.list();
            if (!CollectionUtils.isEmpty(colleges)) {
                for (College college : colleges) {
                    Map<String, Object> scope = new HashMap<>();
                    scope.put("value", college.getId());
                    scope.put("label", college.getCollegeName() != null ? college.getCollegeName() : "未知学院");
                    scope.put("scopeType", 1);
                    scopes.add(scope);
                }
            }
        } catch (Exception e) {
            log.error("获取学院列表异常", e);
        }
        return Result.success(scopes);
    }

    /**
     * 【新增】获取待审核活动列表
     * 仅限管理员访问
     * 对应前端：getPendingAuditActivities
     */
    @GetMapping("/pending-audit")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_COLLEGE_ADMIN')")
    public Result<Page<Activity>> getPendingAuditActivities(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "100") int pageSize) {

        log.info("获取待审核活动列表：pageNum={}, pageSize={}", pageNum, pageSize);

        try {
            Page<Activity> page = activityService.getPendingAuditActivities(pageNum, pageSize);

            // 空值保护
            if (page == null) {
                page = new Page<>(pageNum, pageSize);
                page.setRecords(new ArrayList<>());
                page.setTotal(0L);
            }
            if (page.getRecords() == null) {
                page.setRecords(new ArrayList<>());
            }

            return Result.success(page);
        } catch (Exception e) {
            log.error("获取待审核列表失败", e);
            return Result.error("获取列表失败：" + e.getMessage());
        }
    }

    /**
     * 获取活动列表
     * 【修改】增加 targetMajorId 和 targetClassId 参数支持
     */
    @GetMapping
    public Result<Page<Activity>> getActivityList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String keyword,
            @RequestParam(name = "status", required = false) String statusStr,
            @RequestParam(required = false) String scopeTypeStr,
            @RequestParam(required = false) String targetCollegeIdStr,
            @RequestParam(required = false) String targetMajorIdStr,
            @RequestParam(required = false) String targetClassIdStr,
            @RequestParam(required = false) List<Long> tagIds) {

        // 🔥 修复：添加日志确认收到参数
        log.info(">>> 【Controller】收到请求，原始 statusStr={}", statusStr);

        // 解析参数
        Integer status = parseInteger(statusStr, "status");
        Integer scopeType = parseInteger(scopeTypeStr, "scopeType");
        Long targetCollegeId = parseLong(targetCollegeIdStr, "targetCollegeId");
        Long targetMajorId = parseLong(targetMajorIdStr, "targetMajorId");
        Long targetClassId = parseLong(targetClassIdStr, "targetClassId");

        // 🔥 添加调试日志
        log.info(">>> 【Controller】查询参数：category={}, status={}, scopeType={}, targetCollegeId={}",
                category, status, scopeType, targetCollegeId);

        // 根据 scopeType 自动处理范围参数
        if (scopeType != null) {
            switch (scopeType) {
                case 0: // 全校：清空所有范围ID
                    targetCollegeId = null;
                    targetMajorId = null;
                    targetClassId = null;
                    break;
                case 1: // 学院：只保留学院ID
                    targetMajorId = null;
                    targetClassId = null;
                    break;
                case 2: // 专业：保留学院和专业ID
                    targetClassId = null;
                    break;
                case 3: // 班级：保留所有ID
                    break;
                default:
                    log.warn("未知的 scopeType: {}", scopeType);
            }
        }

        Page<Activity> page = activityService.getActivityList(
                pageNum, pageSize, category, keyword, status,
                scopeType, targetCollegeId, targetMajorId, targetClassId, tagIds);

        // 🔥 添加调试日志
        log.info(">>> 【Controller】查询结果：total={}, records={}",
                page != null ? page.getTotal() : "null",
                page != null && page.getRecords() != null ? page.getRecords().size() : "null");

        if (page == null) {
            log.warn("ActivityService 返回了 null，已自动转换为空 Page 对象");
            page = new Page<>(pageNum, pageSize);
            page.setRecords(new ArrayList<>());
            page.setTotal(0L);
        }
        if (page.getRecords() == null) {
            page.setRecords(new ArrayList<>());
        }

        return Result.success(page);
    }

    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return activity != null ? Result.success(activity) : Result.error("活动不存在");
    }

    /**
     * 创建活动
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_COLLEGE_ADMIN', 'ROLE_ORGANIZER')")
    public Result<Boolean> createActivity(@RequestBody Activity activity) {
        activityService.createActivity(activity);
        return Result.success(true);
    }

    /**
     * 更新活动
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_COLLEGE_ADMIN', 'ROLE_ORGANIZER')")
    public Result<Boolean> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateActivity(activity);
        return Result.success(true);
    }

    /**
     * 删除活动
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_COLLEGE_ADMIN')")
    public Result<Boolean> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success(true);
    }

    /**
     * 审核活动
     * 接收 JSON Body: { "auditStatus": 1, "auditRemark": "原因" }
     * ✅ 修复：直接调用 Service 层的 auditActivity 方法，不再重复写逻辑
     */
    @PostMapping("/{id}/audit")
    @PreAuthorize("hasAnyAuthority('ROLE_SUPER_ADMIN', 'ROLE_COLLEGE_ADMIN')")
    public Result<Boolean> auditActivity(
            @PathVariable Long id,
            @RequestBody Map<String, Object> auditRequest) {

        log.info("收到审核请求：id={}, request={}", id, auditRequest);

        try {
            // 1. 解析 auditStatus
            Integer auditStatus = null;
            Object statusObj = auditRequest.get("auditStatus");
            if (statusObj instanceof Integer) {
                auditStatus = (Integer) statusObj;
            } else if (statusObj instanceof Number) {
                auditStatus = ((Number) statusObj).intValue();
            } else if (statusObj != null) {
                try {
                    auditStatus = Integer.parseInt(statusObj.toString());
                } catch (NumberFormatException e) {
                    return Result.error("审核状态格式错误");
                }
            }

            // 2. 解析 auditRemark (拒绝原因)
            String auditRemark = null;
            Object remarkObj = auditRequest.get("auditRemark");
            if (remarkObj != null) {
                auditRemark = remarkObj.toString().trim();
            }

            // 3. 校验
            if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
                return Result.error("审核状态非法，只能是 1(通过) 或 2(拒绝)");
            }

            // ✅ 关键修复：直接调用 Service 层的 auditActivity 方法
            // 不再在 Controller 中重复写审核逻辑，统一由 Service 处理
            activityService.auditActivity(id, auditStatus, auditRemark);

            log.info("活动审核完成：id={}, auditStatus={}", id, auditStatus);
            return Result.success(true);

        } catch (Exception e) {
            log.error("审核活动异常：id=" + id, e);
            return Result.error("审核失败：" + e.getMessage());
        }
    }

    // ================= 辅助方法 =================

    private Integer parseInteger(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            return Integer.parseInt(str.trim());
        } catch (NumberFormatException e) {
            log.warn("非法 {}: {}", fieldName, str);
            return null;
        }
    }

    private Long parseLong(String str, String fieldName) {
        if (str == null || str.trim().isEmpty()) {
            return null;
        }
        try {
            return Long.parseLong(str.trim());
        } catch (NumberFormatException e) {
            log.warn("非法 {}: {}", fieldName, str);
            return null;
        }
    }
}