package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.User;
import com.campus.activity.security.CurrentUser;
import com.campus.activity.service.AiActivityService;
import com.campus.activity.vo.*;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/**
 * AI活动控制器
 * 核心能力：AI普通生成活动、基于历史风格生成活动、用户端AI智能推荐活动
 */
@RestController
@RequestMapping("/api/ai-activity")
@RequiredArgsConstructor
public class AiActivityController {

    private final AiActivityService aiActivityService;

    // ==================== AI 普通生成（全新生成） ====================
    /**
     * AI全新生成活动
     * 无历史依赖，纯参数驱动生成符合要求的活动
     * @param request 生成请求（含主题、偏好分类、参与人数等基础参数）
     * @return 生成的活动结果（标题、描述、标签、积分等）
     */
    @PostMapping("/generate")
    public Result<AiGenerateResult> generate(@RequestBody AiGenerateRequest request) {
        return Result.success(aiActivityService.generateActivity(request));
    }

    // ==================== 基于历史生成（贴合用户历史风格） ====================
    /**
     * 基于用户历史活动风格生成活动
     * 结合用户过往活动特征，生成个性化活动方案
     * @param request 生成请求（主题、历史活动ID、偏好分类、目标部门）
     * @param currentUser 当前登录用户（关联历史活动归属）
     * @return 生成的活动结果（含历史风格关联信息）
     */
    @PostMapping("/generate-from-history")
    public Result<AiGenerateResult> generateFromHistory(
            @RequestBody GenerateFromHistoryRequest request,
            @CurrentUser User currentUser) {
        return Result.success(aiActivityService.generateFromHistory(
                currentUser.getId(),
                request.getTheme(),
                request.getHistoryActivityIds(),
                request.getPreferredCategory(),
                request.getTargetDept()));
    }

    /**
     * 获取用户历史活动列表（分页）
     * 为基于历史生成提供基础数据支撑
     * @param pageNum 页码（默认1）
     * @param pageSize 每页数量（默认10）
     * @param status 活动状态（默认completed：已完成）
     * @param currentUser 当前登录用户
     * @return 分页的历史活动展示数据
     */
    @GetMapping("/user-history")
    public Result<PageResult<HistoryActivityVO>> getUserHistory(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(defaultValue = "completed") String status,
            @CurrentUser User currentUser) {
        // 查询用户历史活动
        List<Activity> activities = aiActivityService.getUserHistoryActivities(currentUser.getId(), status);
        // 转换为前端展示VO
        List<HistoryActivityVO> voList = activities.stream()
                .map(this::convertToVO)
                .collect(Collectors.toList());
        // 构建分页结果（当前为内存分页，建议优化为物理分页）
        PageResult<HistoryActivityVO> result = PageResult.of(voList, (long) voList.size(), pageNum, pageSize);
        return Result.success(result);
    }

    /**
     * 分析指定历史活动的风格特征
     * 提取历史活动的评分、参与人数、标签、分类等特征
     * @param activityIds 活动ID列表（逗号分隔，例：1,2,3）
     * @param currentUser 当前登录用户
     * @return 历史活动风格分析结果
     */
    @GetMapping("/analyze-style")
    public Result<HistoryStyleAnalysis> analyzeStyle(
            @RequestParam String activityIds,
            @CurrentUser User currentUser) {
        // 转换ID字符串为Long列表
        List<Long> ids = Arrays.stream(activityIds.split(","))
                .map(Long::parseLong)
                .collect(Collectors.toList());
        return Result.success(aiActivityService.analyzeHistoryStyle(currentUser.getId(), ids));
    }

    /**
     * 保存AI生成的活动到数据库
     * 支持普通生成/基于历史生成的活动持久化
     * @param result AI生成的活动结果
     * @param currentUser 当前登录用户（作为活动创建人）
     * @return 保存后的活动实体
     */
    @PostMapping("/save")
    public Result<Activity> saveGenerated(
            @RequestBody AiGenerateResult result,
            @CurrentUser User currentUser) {
        return Result.success(aiActivityService.saveGeneratedActivity(result, currentUser.getId()));
    }

    // ==================== 用户端AI智能推荐 ====================
    /**
     * 获取推荐的优秀活动列表（分页）
     * 筛选已发布+审核通过的优质活动，支持按分类筛选
     * @param pageSize 每页数量（默认5）
     * @param category 活动分类（可选，空则返回全分类）
     * @return 分页的推荐活动列表
     */
    @GetMapping("/recommended-activities")
    public Result<PageResult<Activity>> getRecommendedActivities(
            @RequestParam(defaultValue = "5") Integer pageSize,
            @RequestParam(defaultValue = "") String category) {
        // 查询推荐活动
        List<Activity> activities = aiActivityService.getRecommendedActivities(pageSize, category);
        // 构建分页结果（默认第1页）
        PageResult<Activity> result = PageResult.of(activities, (long) activities.size(), 1, pageSize);
        return Result.success(result);
    }

    /**
     * AI对话式活动推荐
     * 基于自然语言交互，智能推荐匹配用户需求的活动
     * @param request 对话请求（含用户消息、历史对话上下文）
     * @return 对话响应（含AI回复、推荐活动列表）
     */
    @PostMapping("/chat")
    public Result<AiChatResponse> chat(@RequestBody AiChatRequest request) {
        return Result.success(aiActivityService.chatRecommend(request));
    }

    // ==================== 私有辅助方法 ====================
    /**
     * 转换Activity实体为HistoryActivityVO（前端展示用）
     * 处理标签格式、字段映射等适配逻辑
     */
    private HistoryActivityVO convertToVO(Activity activity) {
        HistoryActivityVO vo = new HistoryActivityVO();
        vo.setId(activity.getId());
        vo.setTitle(activity.getTitle());
        vo.setCategory(activity.getCategory());
        vo.setStartTime(activity.getStartTime());
        vo.setEndTime(activity.getEndTime());
        vo.setParticipantCount(activity.getCurrentParticipants());
        vo.setMaxParticipants(activity.getMaxParticipants());
        vo.setScore(activity.getScore());
        // 解析标签（兼容JSON字符串/逗号分隔格式）
        try {
            if (activity.getTags() != null) {
                vo.setTags(Arrays.asList(activity.getTags().replaceAll("[\\[\\]\"]", "").split(",")));
            }
        } catch (Exception e) {
            // 解析失败时设置默认标签
            vo.setTags(Arrays.asList("活动"));
        }
        return vo;
    }

    // ==================== 内部请求参数模型 ====================
    /**
     * 基于历史生成活动的请求参数模型
     * 封装主题、历史活动ID、偏好分类、目标部门等参数
     */
    @Data
    public static class GenerateFromHistoryRequest {
        private String theme;                // 活动主题
        private List<Long> historyActivityIds; // 参考的历史活动ID列表
        private String preferredCategory;    // 偏好的活动分类
        private String targetDept;           // 目标参与部门/院系
    }
}