package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.common.Result;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.AuthService;
import com.campus.activity.utils.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

// 认证授权接口控制器（登录/注册/获取当前用户信息）
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;
    private final UserMapper userMapper;

    /**
     * 用户登录（返回JWT令牌）
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        return Result.success(token);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        authService.register(user);
        return Result.success();
    }

    /**
     * 【修复】获取当前登录用户信息 - 直接查数据库确保 role 正确，并设置默认头像
     */
    @GetMapping("/me")
    public Result<User> me() {
        // 从 SecurityContext 获取用户名
        String username = SecurityUtils.getCurrentUsername();

        if (username == null || username.trim().isEmpty()) {
            throw new RuntimeException("用户未登录或登录信息已失效");
        }

        // 【关键】重新查询数据库获取完整用户信息（包含 role）
        User user = userMapper.selectOne(
                new LambdaQueryWrapper<User>()
                        .eq(User::getUsername, username)
        );

        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        // 确保 role 不为空
        if (user.getRole() == null || user.getRole().trim().isEmpty()) {
            user.setRole("STUDENT");
        }

        // ✅ 新增：如果头像为空，根据角色设置默认头像
        if (user.getAvatar() == null || user.getAvatar().trim().isEmpty()) {
            String defaultAvatar = getDefaultAvatarByRole(user.getRole());
            user.setAvatar(defaultAvatar);
        }

        // 【调试日志】
        System.out.println("【/api/auth/me】返回用户信息: " + user.getUsername()
                + ", role=" + user.getRole()
                + ", avatar=" + user.getAvatar());

        return Result.success(user);
    }

    /**
     * ✅ 新增：根据角色获取默认头像
     */
    private String getDefaultAvatarByRole(String role) {
        if (role == null) {
            return "/static/avatars/default.png";
        }

        switch (role) {
            case "SUPER_ADMIN":
            case "COLLEGE_ADMIN":
                return "/static/avatars/admin.png";
            case "ORGANIZER":
                return "/static/avatars/organizer.png";
            case "STUDENT":
                return "/static/avatars/student.png";
            default:
                return "/static/avatars/default.png";
        }
    }

    // 登录请求参数封装
    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }
}