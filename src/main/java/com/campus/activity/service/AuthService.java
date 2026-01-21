package com.campus.activity.service;

import com.campus.activity.entity.User;

/**
 * 认证授权业务服务接口
 */
public interface AuthService {

    /**
     * 用户登录（校验账号密码，生成JWT令牌）
     */
    String login(String username, String password);

    /**
     * 用户注册（校验用户名唯一性，加密密码后保存）
     */
    void register(User user);
}