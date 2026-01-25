package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 评论实体类
 * 对应数据库comment表
 */
@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 评论ID

    private Long activityId; // 关联活动ID
    private String activityTitle; // 关联活动标题（冗余存储）
    private Long userId; // 评论用户ID
    private String username; // 评论用户名（冗余存储）
    private String content; // 评论内容
    private Integer rating; // 评分（1-5星）

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 评论创建时间
}