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

/**
 * 用户实体类
 * 对应数据库 campus_activity.user 表
 */
@Data
@TableName("`user`")  // 【修改】加反引号包裹，防止 MySQL 关键字冲突
public class User implements UserDetails {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String username;

    // 【关键修复】
    // 原代码: @JsonIgnore (导致无法接收前端传来的密码)
    // 新代码: WRITE_ONLY (允许接收密码用于创建/更新，但在返回JSON时自动忽略密码，保证安全)
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;

    private String nickname;
    private String email;
    private String phone;
    private String avatar;

    @TableField("class_id")
    private Long classId;

    @TableField("college_id")
    private Long collegeId;

    @TableField("college_name")
    private String collegeName;

    @TableField("major_id")
    private Long majorId;

    @TableField("major_name")
    private String majorName;

    @TableField("class_name")
    private String className;

    @TableField("student_no")
    private String studentNo;

    @TableField("is_new_user")
    private Boolean newUser;

    private Integer points;

    @TableField("interest_tags")
    private String interestTags;

    /**
     * 数据库原始角色：STUDENT/ORGANIZER/COLLEGE_ADMIN/SUPER_ADMIN
     */
    private String role;

    /**
     * 【新增】前端使用的简化角色格式
     * ADMIN: 包含 SUPER_ADMIN 和 COLLEGE_ADMIN
     * ORGANIZER: 活动负责人
     * STUDENT: 学生
     */
    @JsonProperty("roleType")
    public String getRoleType() {
        if (role == null) return "STUDENT";
        switch (role) {
            case "SUPER_ADMIN":
            case "COLLEGE_ADMIN":
                return "ADMIN";
            case "ORGANIZER":
                return "ORGANIZER";
            case "STUDENT":
            default:
                return "STUDENT";
        }
    }

    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    // 兼容方法
    public String getCollege() {
        return this.collegeName;
    }

    public void setCollege(String college) {
        this.collegeName = college;
    }

    public String getMajor() {
        return this.majorName;
    }

    public void setMajor(String major) {
        this.majorName = major;
    }

    // UserDetails 实现
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String userRole = (role == null || role.trim().isEmpty()) ? "STUDENT" : role.trim().toUpperCase();
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + userRole));
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return Integer.valueOf(1).equals(status);
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return Integer.valueOf(1).equals(status);
    }
}