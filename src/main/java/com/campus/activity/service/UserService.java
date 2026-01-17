package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.User;

/**
 * 用户服务接口
 */
public interface UserService {

    /**
     * 分页查询用户列表
     */
    Page<User> getUserList(int pageNum, int pageSize, String username, String role, Integer status);

    /**
     * 根据ID查询用户
     */
    User getUserById(Long id);

    /**
     * 创建用户
     */
    void createUser(User user);

    /**
     * 更新用户信息
     */
    void updateUser(User user);

    /**
     * 删除用户
     */
    void deleteUser(Long id);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 重置用户密码
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 更新用户兴趣标签
     */
    void updateUserInterests(Long userId, String interestTags);
}