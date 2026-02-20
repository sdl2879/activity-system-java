package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 专业基础信息表实体类
 * 对应数据库表：major
 */
@Data
@TableName("major")
public class Major {

    /** 专业主键ID，自增 */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 专业编码，全局唯一，如：JTGC01 */
    @TableField("major_code")
    private String majorCode;

    /** 专业名称，如：汽车服务工程技术 */
    @TableField("major_name")
    private String majorName;

    /** 专业简称，如：汽服 */
    @TableField("short_name")
    private String shortName;

    /** 所属学院ID（外键关联college表） */
    @TableField("college_id")
    private Long collegeId;

    /** 所属学院名称（冗余字段） */
    @TableField("college_name")
    private String collegeName;

    /** 专业描述 */
    private String description;

    /** 排序值，同学院内专业排序 */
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