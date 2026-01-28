package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.util.Date;

/**
 * 收藏实体类
 * 对应数据库favorite表
 */
@Data // Lombok注解，自动生成get/set/toString等方法
@TableName("favorite") // 指定数据库表名
public class Favorite {
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 收藏记录ID
    private Long userId; // 用户ID
    private Long activityId; // 活动ID
    private Date createTime; // 收藏创建时间
}