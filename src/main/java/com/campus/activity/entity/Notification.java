package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("notification")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;

    private Long userId;        // 接收用户ID
    private String title;       // 消息标题
    private String content;     // 消息内容
    private String type;        // 类型(activity/system/reminder)
    private Long relatedId;     // 关联业务ID(如活动ID)
    private Boolean isRead;     // 是否已读

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime; // 创建时间
}