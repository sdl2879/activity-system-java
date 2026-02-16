package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import com.campus.activity.vo.*;

import java.util.List;

public interface AiActivityService {

    // ==================== AI 普通生成 ====================
    /**
     * 普通AI生成活动
     * 基于基础请求参数生成符合要求的活动信息
     * @param request 活动生成请求参数（含主题、分类、参与人数等基础信息）
     * @return 生成的活动结果数据
     */
    AiGenerateResult generateActivity(AiGenerateRequest request);

    // ==================== 基于历史风格生成 ====================
    /**
     * 基于用户历史活动风格生成活动（增强版）
     * 支持指定用户、活动主题、特定历史活动ID、偏好分类、目标部门等维度，贴合用户历史风格生成活动
     * @param userId 用户ID（关联历史活动归属）
     * @param theme 活动主题
     * @param historyIds 参考的历史活动ID列表（可选，指定具体历史活动）
     * @param preferredCategory 偏好的活动分类
     * @param targetDept 目标参与部门
     * @return 生成的活动结果数据
     */
    AiGenerateResult generateFromHistory(Long userId, String theme,
                                         List<Long> historyIds,
                                         String preferredCategory,
                                         String targetDept);

    /**
     * 获取用户历史活动列表
     * 为历史风格生成提供基础数据支撑
     * @param userId 用户ID
     * @param status 活动状态（如：已结束、进行中，可选筛选）
     * @return 用户指定状态的历史活动列表
     */
    List<Activity> getUserHistoryActivities(Long userId, String status);

    /**
     * 分析用户历史活动风格
     * 提取历史活动的风格特征、共性标签、统计数据等，为风格化生成提供依据
     * @param userId 用户ID
     * @param activityIds 待分析的历史活动ID列表
     * @return 历史活动风格分析结果
     */
    HistoryStyleAnalysis analyzeHistoryStyle(Long userId, List<Long> activityIds);

    // ==================== 用户端AI智能推荐 ====================
    /**
     * 获取推荐的优秀活动列表
     * 分页返回符合条件的优质活动，支持按分类筛选
     * @param pageSize 每页展示数量
     * @param category 活动类型筛选（可选，传null/空则返回全分类）
     * @return 推荐的活动列表
     */
    List<Activity> getRecommendedActivities(Integer pageSize, String category);

    /**
     * AI对话式活动推荐
     * 基于用户的对话请求（如需求描述、偏好等），智能推荐匹配的活动
     * @param request 对话请求参数（含用户输入的对话内容、上下文等）
     * @return 对话式推荐响应结果
     */
    AiChatResponse chatRecommend(AiChatRequest request);

    // ==================== 通用辅助方法 ====================
    /**
     * 保存AI生成的活动
     * 将AI生成的活动结果持久化到数据库
     * @param result AI生成的活动结果
     * @param userId 关联的用户ID
     * @return 保存后的活动实体
     */
    Activity saveGeneratedActivity(AiGenerateResult result, Long userId);
}