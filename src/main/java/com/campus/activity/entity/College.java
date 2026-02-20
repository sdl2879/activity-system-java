package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 学院基础信息表实体类
 * 对应数据库表：college
 */
@Data
@TableName("college")
public class College {

    /** 学院主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 学院编码，全局唯一，如：JTGC */
    @TableField("college_code")
    private String collegeCode;

    /** 学院名称，如：交通工程学院 */
    @TableField("college_name")
    private String collegeName;

    /** 学院简称，如：交院 */
    @TableField("short_name")
    private String shortName;

    /** 学院描述 */
    private String description;

    /** 排序值，数字越小越靠前 */
    @TableField("sort_order")
    private Integer sortOrder;

    /** 状态：0-禁用，1-启用 */
    private Integer status;

    /** 创建时间 */
    @TableField("create_time")
    private LocalDateTime createTime;

    /** 更新时间 */
    @TableField("update_time")
    private LocalDateTime updateTime;
}