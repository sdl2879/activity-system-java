package com.campus.activity.vo;

import lombok.Data;
import java.util.List;

/**
 * 历史活动风格分析VO
 * 封装用户历史活动的风格特征、共性标签、数据统计及优化建议等分析结果
 */
@Data
public class HistoryStyleAnalysis {
    private String styleCharacteristics; // 风格特征（如：温馨互动型、竞技挑战型等）
    private List<String> commonTags;     // 高频共性标签（历史活动中出现最多的标签列表）
    private Integer avgScore;            // 历史活动平均评分
    private Integer avgParticipants;     // 历史活动平均参与人数
    private String mainCategory;         // 主要活动分类（用户历史活动占比最高的分类）
    private String successFactors;       // 活动成功关键因素（基于历史数据总结）
    private String improvements;         // 活动优化建议（基于历史数据提出的改进方向）
}