package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 班级基础信息实体类
 * 对应数据库表：class（因Java关键字冲突，实体类命名为ClassInfo）
 * 校园三级维度：学院(college) → 专业(major) → 班级(class)
 *
 * @author 开发者
 * @date 2026-03
 */
@Data
@TableName("class")
public class ClassInfo {

    /**
     * 班级主键ID，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 班级编码（全局唯一），如：JTGC012101
     */
    @TableField("class_code")
    private String classCode;

    /**
     * 班级名称，如：汽车服务工程技术2112
     */
    @TableField("class_name")
    private String className;

    /**
     * 年级，如：21级、22级
     */
    private String grade;

    /**
     * 所属专业ID（外键关联major表）
     */
    @TableField("major_id")
    private Long majorId;

    /**
     * 所属专业名称（冗余字段，减少联查）
     */
    @TableField("major_name")
    private String majorName;

    /**
     * 所属学院ID（冗余字段，减少联查）
     */
    @TableField("college_id")
    private Long collegeId;

    /**
     * 所属学院名称（冗余字段，减少联查）
     */
    @TableField("college_name")
    private String collegeName;

    /**
     * 班主任/辅导员姓名
     */
    @TableField("class_teacher")
    private String classTeacher;

    /**
     * 班主任/辅导员电话
     */
    @TableField("class_teacher_phone")
    private String classTeacherPhone;

    /**
     * 同专业内班级排序值（数字越小越靠前）
     */
    @TableField("sort_order")
    private Integer sortOrder;

    /**
     * 状态：0-禁用，1-启用（默认1）
     */
    private Integer status;

    /**
     * 创建时间（数据库自动填充）
     */
    @TableField("create_time")
    private LocalDateTime createTime;

    /**
     * 更新时间（数据库自动更新）
     */
    @TableField("update_time")
    private LocalDateTime updateTime;
}