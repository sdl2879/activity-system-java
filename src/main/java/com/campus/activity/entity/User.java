package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Collections;

@Data
@TableName("user") // 对应数据库user表
public class User implements UserDetails { // 实现SpringSecurity的用户详情接口
    @TableId(type = IdType.AUTO) // 主键自增
    private Long id; // 用户ID

    private String username; // 登录用户名
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY) // 返回前端时隐藏密码
    private String password; // 登录密码（加密存储）
    private String nickname; // 用户昵称
    private String email; // 邮箱
    private String phone; // 手机号
    private String avatar; // 头像地址
    private String college; // 学院
    private String major; // 专业
    @TableField("student_no") // 映射数据库student_no字段
    private String studentNo; // 学号
    @TableField("is_new_user") // 映射数据库is_new_user字段
    private Boolean newUser; // 是否新用户
    private Integer points; // 积分

    @TableField("interest_tags") // 映射数据库interest_tags字段
    private String interestTags; // JSON格式存储兴趣标签

    private String role; // 角色：STUDENT/ORGANIZER/COLLEGE_ADMIN/SUPER_ADMIN
    private Integer status; // 状态：0-禁用 1-正常

    @TableField(fill = FieldFill.INSERT) // 插入时自动填充
    private LocalDateTime createTime; // 创建时间

    @TableField(fill = FieldFill.INSERT_UPDATE) // 插入/更新时自动填充
    private LocalDateTime updateTime; // 更新时间

    // UserDetails 接口实现：获取用户权限
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String effectiveRole = "ADMIN".equals(role) ? "SUPER_ADMIN" : role;
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + effectiveRole));
    }

    // 账户是否未过期（默认永不过期）
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    // 账户是否未锁定（关联status字段）
    @Override
    public boolean isAccountNonLocked() {
        return status == 1;
    }

    // 凭证是否未过期（默认永不过期）
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    // 账户是否启用（关联status字段）
    @Override
    public boolean isEnabled() {
        return status == 1;
    }
}