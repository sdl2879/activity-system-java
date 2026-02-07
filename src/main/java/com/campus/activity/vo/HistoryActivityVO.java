package com.campus.activity.vo;

import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 历史活动展示VO
 * 用于封装用户历史参与/创建活动的展示数据
 */
@Data
public class HistoryActivityVO {
    private Long id;                // 活动ID
    private String title;           // 活动标题
    private String category;        // 活动分类
    private LocalDateTime startTime;// 活动开始时间
    private LocalDateTime endTime;  // 活动结束时间
    private Integer participantCount;// 实际参与人数
    private Integer maxParticipants;// 最大参与人数
    private Integer score;          // 活动评分
    private List<String> tags;      // 活动标签列表
    private String coverImage;      // 活动封面图URL
    private String status;          // 活动状态（如：已结束、进行中、已取消）
}