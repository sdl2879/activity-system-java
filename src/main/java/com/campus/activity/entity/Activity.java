package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity") // 映射数据库activity表
public class Activity {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 活动ID

    private String title; // 活动标题
    private String description; // 活动描述
    private String category; // 活动分类：学术、文体、志愿、社团等
    private String tags; // 活动标签（JSON格式存储）
    private String location; // 活动地点

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8") // 序列化时格式化日期
    private LocalDateTime startTime; // 活动开始时间

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8") // 序列化时格式化日期
    private LocalDateTime endTime; // 活动结束时间

    private Integer score; // 活动学分/积分
    private Integer maxParticipants; // 最大参与人数
    private Integer currentParticipants; // 当前参与人数
    private String coverImage; // 活动封面图地址
    private String attachments; // 活动附件（JSON格式存储）

    private Long organizerId; // 组织者ID
    private String organizerName; // 组织者名称

    private Integer status; // 活动状态：0-草稿 1-待审核 2-已发布 3-进行中 4-已结束 5-已取消
    private Integer auditStatus; // 审核状态：0-待审核 1-通过 2-拒绝
    private String auditRemark; // 审核-备注

    private Integer viewCount; // 浏览量
    private Integer likeCount; // 点赞数

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    private LocalDateTime updateTime; // 更新时间
}