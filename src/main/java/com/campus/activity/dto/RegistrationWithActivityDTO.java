package com.campus.activity.dto;

import com.campus.activity.entity.Activity;
import lombok.Data;
import java.time.LocalDateTime;

@Data
public class RegistrationWithActivityDTO {
    // --- 1. 报名记录基础字段 ---
    private Long id;
    private Long userId;
    private Long activityId;
    private Integer status;
    private LocalDateTime createTime;

    // --- 2. 【关键修复】嵌套的活动对象 ---
    // Service 层会将查询到的 Activity 实体直接设置到这里
    private Activity activity;

    // --- 3. (可选) 保留扁平化字段 ---
    // 如果你前端需要直接访问 activity.title 而不是 activity.getTitle()，可以保留这些
    // 但通常在 Service 层组装好 activity 对象后，这些扁平化字段就不需要了，除非你有特殊需求。
    // 为了代码整洁，建议只保留上面的 'private Activity activity;'
    // 如果前端确实需要扁平化数据，可以在 Controller 层转换，或者保留以下字段并在 Service 层手动赋值：

    /*
    private String activityTitle;
    private String activityLocation;
    private LocalDateTime activityStartTime;
    // ... 其他扁平化字段
    */
}