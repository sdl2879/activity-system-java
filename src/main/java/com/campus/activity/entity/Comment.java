package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("comment")
public class Comment {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long activityId;
    private String activityTitle;
    private Long userId;
    private String username;
    private String content;
    private Integer rating; // 1-5星评分
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
