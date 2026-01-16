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
@TableName("user")
public class User implements UserDetails {
    @TableId(type = IdType.AUTO)
    private Long id;
    
    private String username;
    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    private String password;
    private String nickname;
    private String email;
    private String phone;
    private String avatar;
    private String college;
    private String major;
    @TableField("student_no")
    private String studentNo;
    @TableField("is_new_user")
    private Boolean newUser;
    private Integer points;
    
    @TableField("interest_tags")
    private String interestTags; // JSON格式存储兴趣标签
    
    private String role; // STUDENT, ORGANIZER, COLLEGE_ADMIN, SUPER_ADMIN
    private Integer status; // 0-禁用 1-正常
    
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
    
    // UserDetails 接口实现
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        String effectiveRole = "ADMIN".equals(role) ? "SUPER_ADMIN" : role;
        return Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + effectiveRole));
    }
    
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }
    
    @Override
    public boolean isAccountNonLocked() {
        return status == 1;
    }
    
    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }
    
    @Override
    public boolean isEnabled() {
        return status == 1;
    }
}
