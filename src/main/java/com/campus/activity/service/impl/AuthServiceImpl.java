package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.security.JwtTokenProvider;
import com.campus.activity.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

// 认证授权业务服务实现类
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    // 注入依赖
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    public String login(String username, String password) {
        // 根据用户名查询用户
        User user = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, username));

        // 校验用户是否存在、密码是否匹配
        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        // 校验账号是否启用
        if (user.getStatus() == 0) {
            throw new RuntimeException("账号已被禁用");
        }

        // 生成并返回JWT令牌
        return jwtTokenProvider.generateToken(username);
    }

    @Override
    public void register(User user) {
        // 校验用户名是否已存在
        User existUser = userMapper.selectOne(new LambdaQueryWrapper<User>()
                .eq(User::getUsername, user.getUsername()));

        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        // 填充默认值并加密密码
        user.setPassword(passwordEncoder.encode(user.getPassword())); // 密码加密
        user.setRole("STUDENT"); // 默认角色：学生
        user.setStatus(1); // 默认状态：启用
        if (user.getNewUser() == null) {
            user.setNewUser(true);
        }
        if (user.getPoints() == null) {
            user.setPoints(0);
        }
        // 保存用户
        userMapper.insert(user);
    }
}