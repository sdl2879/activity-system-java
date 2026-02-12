package com.campus.activity.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动推荐记录VO
 * 用于封装用户的活动推荐行为记录（含推荐结果、用户行为、匹配度等核心信息）
 */
@Data
public class RecommendRecordVO {

    /**
     * 推荐记录ID（主键）
     */
    private Long id;

    /**
     * 被推荐用户ID
     */
    private Long userId;

    /**
     * 被推荐用户名称
     */
    private String userName;

    /**
     * 推荐的活动ID
     */
    private Long activityId;

    /**
     * 推荐的活动标题
     */
    private String activityTitle;

    /**
     * 活动与用户的匹配度（0.0-1.0，数值越高匹配度越高）
     */
    private Double matchScore;

    /**
     * 推荐理由（如：用户兴趣标签匹配、历史参与同类活动）
     */
    private String reason;

    /**
     * 推荐优先级（1-高，2-中，3-低）
     */
    private Integer priority;

    /**
     * 用户行为（如：点击、收藏、报名、忽略，记录用户对推荐结果的操作）
     */
    private String userAction;

    /**
     * 推荐场景（如：首页推荐、个性化推送、对话式推荐）
     */
    private String scene;

    /**
     * 用户兴趣标签（如：学术、文体、志愿，用于说明推荐的标签依据）
     */
    private List<String> userTags;

    /**
     * 推荐生成时间
     */
    private LocalDateTime createTime;
}