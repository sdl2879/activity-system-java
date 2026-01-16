package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("user_behavior")
public class UserBehavior {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private Long activityId;
    private String behaviorType; // view, click, share, search
    private String behaviorData;
    private Integer duration;
    private String deviceType;
    private String source;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
