package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.RecommendService;
import com.campus.activity.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * 用户服务实现类
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final RecommendService recommendService;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Page<User> getUserList(int pageNum, int pageSize, String username, String role, Integer status) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();

        if (username != null && !username.isEmpty()) {
            wrapper.like(User::getUsername, username);
        }
        if (role != null && !role.isEmpty()) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }

        wrapper.orderByDesc(User::getCreateTime);

        return userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    @Override
    public User getUserById(Long id) {
        return userMapper.selectById(id);
    }

    @Override
    public void createUser(User user) {
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername())
        );

        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        if (user.getNewUser() == null) {
            user.setNewUser(true);
        }
        if (user.getPoints() == null) {
            user.setPoints(0);
        }
        userMapper.insert(user);
    }

    @Override
    public void updateUser(User user) {
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getNickname() != null) existing.setNickname(user.getNickname());
        if (user.getEmail() != null) existing.setEmail(user.getEmail());
        if (user.getPhone() != null) existing.setPhone(user.getPhone());
        if (user.getAvatar() != null) existing.setAvatar(user.getAvatar());
        if (user.getCollege() != null) existing.setCollege(user.getCollege());
        if (user.getMajor() != null) existing.setMajor(user.getMajor());
        if (user.getStudentNo() != null) existing.setStudentNo(user.getStudentNo());
        if (user.getNewUser() != null) existing.setNewUser(user.getNewUser());
        if (user.getPoints() != null) existing.setPoints(user.getPoints());
        if (user.getInterestTags() != null) existing.setInterestTags(user.getInterestTags());
        if (user.getRole() != null) existing.setRole(user.getRole());
        if (user.getStatus() != null) existing.setStatus(user.getStatus());

        userMapper.updateById(existing);
        recommendService.clearUserRecommendCache(existing.getId());
    }

    @Override
    public void deleteUser(Long id) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if ("SUPER_ADMIN".equals(user.getRole())) {
            throw new RuntimeException("不能删除超级管理员账号");
        }

        userMapper.deleteById(id);
        recommendService.clearUserRecommendCache(id);
    }

    @Override
    public void updateUserStatus(Long id, Integer status) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setStatus(status);
        userMapper.updateById(user);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    @Override
    public void updateUserInterests(Long userId, String interestTags) {
        User user = userMapper.selectById(userId);
        if (user != null) {
            user.setInterestTags(interestTags);
            userMapper.updateById(user);
            recommendService.clearUserRecommendCache(userId);
        }
    }
}