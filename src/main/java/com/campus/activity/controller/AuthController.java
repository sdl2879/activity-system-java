package com.campus.activity.controller;

import com.campus.activity.common.Result;
import com.campus.activity.entity.User;
import com.campus.activity.service.AuthService;
import com.campus.activity.utils.SecurityUtils;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    
    private final AuthService authService;
    
    @PostMapping("/login")
    public Result<String> login(@RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        return Result.success(token);
    }
    
    @PostMapping("/register")
    public Result<Void> register(@RequestBody User user) {
        authService.register(user);
        return Result.success();
    }

    @GetMapping("/me")
    public Result<User> me() {
        User user = SecurityUtils.getCurrentUser();
        if (user == null) {
            throw new RuntimeException("用户未登录或登录信息已失效");
        }
        return Result.success(user);
    }
    
    @Data
    static class LoginRequest {
        private String username;
        private String password;
    }
}
