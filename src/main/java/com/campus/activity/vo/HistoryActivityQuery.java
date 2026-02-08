package com.campus.activity.vo;

import lombok.Data;
import java.time.LocalDateTime;

/**
 * 历史活动查询参数
 */
@Data
public class HistoryActivityQuery {
    private Integer pageNum = 1;
    private Integer pageSize = 10;
    private String status = "completed";     // 默认查询已完成的活动
    private String category;                 // 按类型筛选
    private LocalDateTime startTimeFrom;     // 时间范围
    private LocalDateTime startTimeTo;
    private String keyword;                  // 关键词搜索
}