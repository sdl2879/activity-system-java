package com.campus.activity.dto;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import lombok.Data;

import java.time.LocalDateTime;

// 报名记录关联活动信息DTO
@Data
public class RegistrationWithActivityDTO {
    // 报名记录基础字段
    private Long id;
    private Long userId;
    private Long activityId;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    // 关联的活动信息
    private Activity activity;

    /**
     * 转换方法：Registration+Activity -> DTO
     */
    public static RegistrationWithActivityDTO from(Registration registration, Activity activity) {
        RegistrationWithActivityDTO dto = new RegistrationWithActivityDTO();
        dto.setId(registration.getId());
        dto.setUserId(registration.getUserId());
        dto.setActivityId(registration.getActivityId());
        dto.setStatus(registration.getStatus());
        dto.setRemark(registration.getRemark());
        dto.setCreateTime(registration.getCreateTime());
        dto.setUpdateTime(registration.getUpdateTime());
        dto.setActivity(activity);
        return dto;
    }
}