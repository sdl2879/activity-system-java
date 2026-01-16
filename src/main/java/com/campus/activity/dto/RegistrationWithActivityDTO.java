package com.campus.activity.dto;

import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Registration;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class RegistrationWithActivityDTO {
    private Long id;
    private Long userId;
    private Long activityId;
    private Integer status;
    private String remark;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Activity activity;
    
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
