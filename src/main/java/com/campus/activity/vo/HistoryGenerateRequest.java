package com.campus.activity.vo;

import lombok.Data;
import java.util.List;

/**
 * 基于历史生成请求
 */
@Data
public class HistoryGenerateRequest {
    private String theme;                    // 活动主题/描述
    private List<Long> historyActivityIds;   // 选中的历史活动ID列表
    private String preferredCategory;        // 偏好类型（可选）
    private String targetDept;               // 目标院系（可选）
}