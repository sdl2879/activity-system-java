package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity")
public class Activity {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String title;
    private String description;
    private String category; // 学术、文体、志愿、社团等
    private String tags; // JSON格式存储标签
    private String location;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime startTime;
    
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime endTime;
    
    private Integer score;
    private Integer maxParticipants;
    private Integer currentParticipants;
    private String coverImage;
    private String attachments; // JSON格式存储附件
    
    private Long organizerId;
    private String organizerName;
    
    private Integer status; // 0-草稿 1-待审核 2-已发布 3-进行中 4-已结束 5-已取消
    private Integer auditStatus; // 0-待审核 1-通过 2-拒绝
    private String auditRemark;
    
    private Integer viewCount;
    private Integer likeCount;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
