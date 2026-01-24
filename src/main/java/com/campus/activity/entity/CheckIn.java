package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("check_in") // 签到记录表
public class CheckIn {
    @TableId(type = IdType.AUTO) // 自增ID
    private Long id;

    private Long activityId;    // 活动ID
    private Long userId;        // 用户ID
    private LocalDateTime checkInTime; // 签到时间
    private String checkInType; // 签到方式(qrcode/location/manual)
    private String location;    // 位置信息
    private String remark;      // 备注
    @TableField(fill = FieldFill.INSERT) // 自动填充创建时间
    private LocalDateTime createTime;
}