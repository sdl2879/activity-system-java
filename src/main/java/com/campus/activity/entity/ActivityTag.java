package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("activity_tag") // 映射数据库activity_tag表
public class ActivityTag {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 标签ID

    private String name; // 标签名称
    private String category; // 标签分类
    private String color; // 标签颜色
    private String icon; // 标签图标
    private String description; // 标签描述
    private Integer usageCount; // 使用次数
    private Integer status; // 状态：0-禁用 1-启用
    private Integer sortOrder; // 排序序号

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    private LocalDateTime updateTime; // 更新时间
}