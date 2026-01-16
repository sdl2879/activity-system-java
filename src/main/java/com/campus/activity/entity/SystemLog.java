package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("system_log")
public class SystemLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private Long userId;
    private String username;
    private String operation;
    private String method;
    private String params;
    private String ip;
    private String location;
    private Integer status; // 0-失败 1-成功
    private String errorMsg;
    private Integer executionTime;
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
