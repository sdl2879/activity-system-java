package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 活动标签实体类
 * 对应数据库表: activity_tag
 *
 * @author 校园活动系统
 * @since 2026-03-11
 */
@Data
@TableName("activity_tag")
public class ActivityTag {

    /**
     * 主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 标签名称，如：学术讲座、编程竞赛
     */
    private String name;

    /**
     * 标签分类名称，如：学术、文体、志愿
     */
    private String category;

    /**
     * 父分类ID，NULL表示一级分类
     * 用于自关联，指向同表的分类ID
     */
    @TableField("parent_id")
    private Long parentId;

    /**
     * 层级: 1-一级分类 2-二级标签
     */
    private Integer level;

    /**
     * 类型: 1-分类 2-标签
     */
    @TableField("tag_type")
    private Integer tagType;

    /**
     * 标签展示颜色，16进制，如：#1890FF
     */
    private String color;

    /**
     * 标签图标，如：icon-academic-lecture
     */
    private String icon;

    /**
     * 标签描述
     */
    private String description;

    /**
     * 标签使用次数
     */
    @TableField("usage_count")
    private Integer usageCount;

    /**
     * 状态: 0-禁用 1-启用
     */
    private Integer status;

    /**
     * 排序，数字越小越靠前
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // ==================== 业务常量 ====================

    /** 类型：分类 */
    public static final int TYPE_CATEGORY = 1;
    /** 类型：标签 */
    public static final int TYPE_TAG = 2;

    /** 层级：一级（分类） */
    public static final int LEVEL_FIRST = 1;
    /** 层级：二级（标签） */
    public static final int LEVEL_SECOND = 2;

    // ==================== 便捷方法 ====================

    /**
     * 是否为分类
     */
    public boolean isCategory() {
        return tagType != null && tagType == TYPE_CATEGORY;
    }

    /**
     * 是否为标签
     */
    public boolean isTag() {
        return tagType != null && tagType == TYPE_TAG;
    }
}