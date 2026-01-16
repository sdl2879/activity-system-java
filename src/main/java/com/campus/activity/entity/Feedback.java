package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("feedback")
public class Feedback {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long activityId;
    private Long userId;
    private Integer overallRating; // 1-5
    private Integer contentRating;
    private Integer organizationRating;
    private Integer venueRating;
    private String suggestions;
    private String highlights;
    private Boolean wouldRecommend;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
