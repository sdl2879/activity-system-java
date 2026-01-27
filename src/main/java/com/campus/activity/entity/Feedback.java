package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback") // 映射数据库feedback活动反馈表
public class Feedback {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 反馈记录ID

    private Long activityId; // 关联活动ID
    private Long userId; // 反馈用户ID
    private Integer overallRating; // 总体评分（1-5星）
    private Integer contentRating; // 内容评分
    private Integer organizationRating; // 组织评分
    private Integer venueRating; // 场地评分
    private String suggestions; // 改进建议
    private String highlights; // 亮点评价
    private Boolean wouldRecommend; // 是否推荐该活动

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 反馈提交时间
}