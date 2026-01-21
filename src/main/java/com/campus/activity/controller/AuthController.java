package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.User;
import com.campus.activity.service.AuthService;
import com.campus.activity.utils.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

// 认证授权接口控制器（登录/注册/获取当前用户信息）
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    // 注入认证服务
    private final AuthService authService;

    /**
     * 用户登录（返回JWT令牌）
     */
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        return Result.success(token); // 返回登录成功的JWT令牌
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) { // 用户注册信息
        authService.register(user);
        return Result.success();
    }

    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/me")
    public Result<User> me() {
        User user = SecurityUtils.getCurrentUser(); // 从上下文获取当前登录用户
        if (user == null) {
            throw new RuntimeException("用户未登录或登录信息已失效");
        }
        return Result.success(user);
    }

    // 登录请求参数封装（用户名+密码）
    @Data
    static class LoginRequest {
        private String username; // 登录用户名
        private String password; // 登录密码
    }
}