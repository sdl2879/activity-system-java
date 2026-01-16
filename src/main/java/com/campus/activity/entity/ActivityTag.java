package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_tag")
public class ActivityTag {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String name;
    private String category;
    private String color;
    private String icon;
    private String description;
    private Integer usageCount;
    private Integer status; // 0-禁用 1-启用
    private Integer sortOrder;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
