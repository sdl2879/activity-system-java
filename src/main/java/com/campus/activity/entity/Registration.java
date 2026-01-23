package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("registration") // 映射数据库registration活动报名表
public class Registration {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 报名记录ID

    private Long userId; // 报名用户ID
    private Long activityId; // 关联活动ID
    private Integer status; // 报名状态：0-已报名 1-已签到 2-已取消
    private String remark; // 报名备注

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 报名创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    private LocalDateTime updateTime; // 报名更新时间
}