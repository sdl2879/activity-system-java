package com.campus.activity.vo;

import lombok.Data;
import java.util.List;

@Data
public class AiGenerateResult {

    /**
     * 生成的标题
     */
    private String title;

    /**
     * 生成的描述
     */
    private String description;

    /**
     * 建议的分类
     */
    private String category;

    /**
     * 建议的标签
     */
    private List<String> tags;

    /**
     * 建议的积分
     */
    private Integer score;

    /**
     * 建议的时长（小时）
     */
    private Integer duration;

    /**
     * 建议的最大参与人数
     */
    private Integer maxParticipants;

    /**
     * AI生成的原始内容
     */
    private String rawContent;

    /**
     * 生成状态：success/failed
     */
    private String status;

    /**
     * 错误信息
     */
    private String errorMessage;

    // ==================== 基于历史生成的扩展字段 ====================

    /**
     * 是否基于历史活动风格生成
     */
    private Boolean generatedFromHistory = false;

    /**
     * 引用的历史活动ID列表
     */
    private List<Long> referencedHistoryIds;

    /**
     * 历史风格分析
     */
    private HistoryAnalysis historyAnalysis;

    /**
     * 与历史活动的对比数据
     */
    private HistoryComparison historyComparison;

    /**
     * 基于历史推荐的地点
     */
    private String suggestedLocation;

    /**
     * 历史风格分析内部类
     */
    @Data
    public static class HistoryAnalysis {
        /**
         * 风格特征描述
         */
        private String styleCharacteristics;

        /**
         * 成功要素总结
         */
        private String successFactors;

        /**
         * 改进建议
         */
        private String improvements;
    }

    /**
     * 历史对比数据内部类
     */
    @Data
    public static class HistoryComparison {
        /**
         * 参与人数趋势：up-上升 down-下降 flat-持平
         */
        private String participantTrend;

        /**
         * 预测的参与人数
         */
        private Integer predictedParticipants;

        /**
         * 参与人数分析说明
         */
        private String participantAnalysis;

        /**
         * 预测热度评分（1-5星）
         */
        private Double predictedPopularity;

        /**
         * 与历史活动的相似度评分（如：85%）
         */
        private String similarityScore;
    }
}