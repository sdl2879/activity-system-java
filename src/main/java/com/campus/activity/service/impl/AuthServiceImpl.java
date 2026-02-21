package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.security.JwtTokenProvider;
import com.campus.activity.service.AuthService;
import jakarta.annotation.PostConstruct; // 【修改】javax → jakarta
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    /**
     * 【临时】启动时重置admin密码为 admin123
     * 仅用于开发环境，生产环境请删除此方法
     */
    @PostConstruct
    public void initAdminPassword() {
        String adminUsername = "admin";
        String rawPassword = "admin123";

        // 生成新密码
        String encodedPassword = passwordEncoder.encode(rawPassword);
        log.info("重置admin密码，新密码加密后: {}", encodedPassword);

        // 更新数据库
        int updated = userMapper.update(null,
                new LambdaUpdateWrapper<User>()
                        .eq(User::getUsername, adminUsername)
                        .set(User::getPassword, encodedPassword)
        );

        if (updated > 0) {
            log.info("admin密码重置成功，现在可以用 admin / admin123 登录");
        }
    }

    @Override
    public String login(String username, String password) {
        log.info("登录请求 - 用户名: {}", username);

        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        if (user == null) {
            log.error("用户不存在: {}", username);
            throw new RuntimeException("用户名或密码错误");
        }

        String storedPassword = user.getPassword();

        boolean matches;
        if (storedPassword != null && storedPassword.startsWith("$2")) {
            matches = passwordEncoder.matches(password, storedPassword);
        } else {
            String md5Password = DigestUtils.md5DigestAsHex(password.getBytes(StandardCharsets.UTF_8));
            matches = md5Password.equalsIgnoreCase(storedPassword);
        }

        if (!matches) {
            log.error("密码不匹配");
            throw new RuntimeException("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        log.info("登录成功: {}", username);
        return jwtTokenProvider.generateToken(username);
    }

    @Override
    public void register(User user) {
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));

        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setRole("STUDENT");
        user.setStatus(1);
        if (user.getNewUser() == null) {
            user.setNewUser(true);
        }
        if (user.getPoints() == null) {
            user.setPoints(0);
        }
        userMapper.insert(user);
    }
}