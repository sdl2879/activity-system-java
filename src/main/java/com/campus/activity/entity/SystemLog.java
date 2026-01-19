package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统操作日志实体类
 * 用于记录用户的关键操作（如登录、发布活动、审核等），便于审计和追踪。
 */
@Data
@TableName("system_log")
public class SystemLog {

    @TableId(type = IdType.ASSIGN_ID)
    private Long id; // 主键ID

    private String module; // 功能模块 (如：用户管理、活动管理)

    // 操作类型：LOGIN(登录), CREATE(新增), UPDATE(修改), DELETE(删除), AUDIT(审核)
    private String operation;

    private String method; // 请求方法 (GET/POST/PUT/DELETE)
    private String uri; // 请求接口路径
    private Long userId; // 操作用户ID
    private String username; // 操作用户名 (冗余字段，方便查询)

    private String ip; // 操作者IP地址
    private String userAgent; // 浏览器或客户端信息

    private Integer status; // 执行状态：1-成功，0-失败
    private String errorMsg; // 失败时的错误信息
    private Long costTime; // 耗时 (毫秒)

    private LocalDateTime createTime; // 日志记录时间
}