package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.UserMapper;
import com.campus.activity.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.regex.Pattern;

/**
 * 用户服务实现类
 * 支持角色：STUDENT(学生)、ORGANIZER(组织者)、COLLEGE_ADMIN(院系管理员)、SUPER_ADMIN(系统管理员)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    // 密码复杂度正则（从接口常量获取）
    private static final Pattern PASSWORD_PATTERN = Pattern.compile(PASSWORD_REGEX);
    // 允许调用列表接口的角色
    private static final List<String> LIST_API_ALLOW_ROLES = Arrays.asList(ROLE_SUPER_ADMIN, ROLE_COLLEGE_ADMIN);

    /**
     * 分页查询用户列表（新增班级/创建时间筛选）
     */
    @Override
    public Page<User> getUserList(int pageNum, int pageSize, String username, String role, Integer status,
                                  String college, String major, String className, Integer minPoints, Integer maxPoints,
                                  LocalDate createTimeStart, LocalDate createTimeEnd) {
        // 1. 分页参数合法性校验
        if (pageNum < MIN_PAGE_NUM || pageSize < MIN_PAGE_SIZE || pageSize > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(String.format("页码需≥%d，每页条数需在%d-%d之间",
                    MIN_PAGE_NUM, MIN_PAGE_SIZE, MAX_PAGE_SIZE));
        }

        // 2. 操作权限校验
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new SecurityException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();
        if (!LIST_API_ALLOW_ROLES.contains(currentRole)) {
            throw new SecurityException("无权限访问用户列表");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        String currentCollege = currentUser.getCollegeName();

        // 3. 数据权限控制
        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            wrapper.eq(User::getCollegeName, currentCollege);
        } else {
            if (StringUtils.hasText(college)) {
                wrapper.eq(User::getCollegeName, college);
            }
        }

        // 4. 通用筛选条件
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username.trim());
        }
        if (StringUtils.hasText(role)) {
            wrapper.eq(User::getRole, role);
        }
        if (status != null) {
            wrapper.eq(User::getStatus, status);
        }
        if (StringUtils.hasText(major)) {
            wrapper.eq(User::getMajorName, major);
        }
        if (StringUtils.hasText(className)) {
            wrapper.eq(User::getClassName, className.trim());
        }
        if (minPoints != null) {
            wrapper.ge(User::getPoints, minPoints);
        }
        if (maxPoints != null) {
            wrapper.le(User::getPoints, maxPoints);
        }
        if (createTimeStart != null) {
            wrapper.ge(User::getCreateTime, LocalDateTime.of(createTimeStart, LocalTime.MIN));
        }
        if (createTimeEnd != null) {
            wrapper.le(User::getCreateTime, LocalDateTime.of(createTimeEnd, LocalTime.MAX));
        }

        wrapper.orderByDesc(User::getCreateTime);

        return userMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
    }

    /**
     * 根据ID查询用户
     */
    @Override
    public User getUserById(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new NoSuchElementException("用户不存在");
        }
        checkDataPermission(user);
        return user;
    }

    /**
     * 创建用户 - 【关键修复】保存 collegeId/majorId/classId
     */
    @Override
    public void createUser(User user) {
        // 1. 非空校验
        if (user == null || !StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        String username = user.getUsername().trim();
        String rawPassword = user.getPassword().trim();

        // 2. 用户名重复校验
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, username)
        );
        if (existUser != null) {
            throw new IllegalStateException("用户名已存在：" + username);
        }

        // 3. 角色合法性校验
        String role = user.getRole();
        if (!StringUtils.hasText(role)) {
            user.setRole(ROLE_STUDENT);
        } else if (!Arrays.asList(ROLE_STUDENT, ROLE_ORGANIZER, ROLE_COLLEGE_ADMIN, ROLE_SUPER_ADMIN).contains(role)) {
            throw new IllegalArgumentException("无效的角色：" + role);
        }

        // 4. 密码加密
        if (!PASSWORD_PATTERN.matcher(rawPassword).matches()) {
            throw new IllegalArgumentException("密码需为8-20位，包含字母和数字");
        }
        user.setPassword(passwordEncoder.encode(rawPassword));

        // 5. 默认值设置
        if (user.getStatus() == null) {
            user.setStatus(STATUS_NORMAL);
        }
        if (user.getNewUser() == null) {
            user.setNewUser(true);
        }
        if (user.getPoints() == null) {
            user.setPoints(MIN_POINTS);
        }
        if (user.getCreateTime() == null) {
            user.setCreateTime(LocalDateTime.now());
        }

        // 【关键修复】确保ID字段也被保存（前端传了ID和名称，都要保存）
        log.info("创建用户：username={}, collegeId={}, collegeName={}, majorId={}, majorName={}, classId={}, className={}",
                username,
                user.getCollegeId(), user.getCollegeName(),
                user.getMajorId(), user.getMajorName(),
                user.getClassId(), user.getClassName());

        userMapper.insert(user);
    }

    /**
     * 更新用户信息 - 【关键修复】更新 collegeId/majorId/classId
     */
    @Override
    public void updateUser(User user) {
        // 1. 非空校验
        if (user == null || user.getId() == null || user.getId() <= 0) {
            throw new IllegalArgumentException("用户ID不能为空且需大于0");
        }

        // 2. 存在性校验
        User existing = userMapper.selectById(user.getId());
        if (existing == null) {
            throw new NoSuchElementException("用户不存在，ID：" + user.getId());
        }

        // 3. 权限校验
        checkUpdatePermission(existing, user);

        // 4. 【关键修复】更新所有字段，包括ID和名称
        if (StringUtils.hasText(user.getNickname())) {
            existing.setNickname(user.getNickname().trim());
        }
        if (StringUtils.hasText(user.getEmail())) {
            existing.setEmail(user.getEmail().trim());
        }
        if (StringUtils.hasText(user.getPhone())) {
            existing.setPhone(user.getPhone().trim());
        }
        if (StringUtils.hasText(user.getAvatar())) {
            existing.setAvatar(user.getAvatar().trim());
        }

        // 【关键修复】更新学院ID和名称
        if (user.getCollegeId() != null) {
            existing.setCollegeId(user.getCollegeId());
        }
        if (StringUtils.hasText(user.getCollegeName())) {
            existing.setCollegeName(user.getCollegeName().trim());
        }

        // 【关键修复】更新专业ID和名称
        if (user.getMajorId() != null) {
            existing.setMajorId(user.getMajorId());
        }
        if (StringUtils.hasText(user.getMajorName())) {
            existing.setMajorName(user.getMajorName().trim());
        }

        // 【关键修复】更新班级ID和名称
        if (user.getClassId() != null) {
            existing.setClassId(user.getClassId());
        }
        if (StringUtils.hasText(user.getClassName())) {
            existing.setClassName(user.getClassName().trim());
        }

        if (StringUtils.hasText(user.getStudentNo())) {
            existing.setStudentNo(user.getStudentNo().trim());
        }
        if (user.getNewUser() != null) {
            existing.setNewUser(user.getNewUser());
        }
        if (user.getPoints() != null) {
            existing.setPoints(user.getPoints());
        }
        if (StringUtils.hasText(user.getInterestTags())) {
            existing.setInterestTags(user.getInterestTags().trim());
        }
        if (StringUtils.hasText(user.getRole())) {
            existing.setRole(user.getRole());
        }
        if (user.getStatus() != null) {
            existing.setStatus(user.getStatus());
        }

        log.info("更新用户：ID={}, collegeId={}, collegeName={}, majorId={}, majorName={}, classId={}, className={}",
                user.getId(),
                existing.getCollegeId(), existing.getCollegeName(),
                existing.getMajorId(), existing.getMajorName(),
                existing.getClassId(), existing.getClassName());

        userMapper.updateById(existing);
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(Long id) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new NoSuchElementException("用户不存在，ID：" + id);
        }
        if (ROLE_SUPER_ADMIN.equals(user.getRole())) {
            throw new SecurityException("不能删除超级管理员账号");
        }
        checkDataPermission(user);

        userMapper.deleteById(id);
    }

    /**
     * 批量删除用户
     */
    @Override
    public void batchDeleteUser(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("请选择要删除的用户");
        }
        List<Long> validIds = ids.stream()
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .toList();
        if (validIds.isEmpty()) {
            throw new IllegalArgumentException("无有效用户ID");
        }

        List<User> users = userMapper.selectBatchIds(validIds);
        for (User user : users) {
            if (ROLE_SUPER_ADMIN.equals(user.getRole())) {
                throw new SecurityException("不能删除超级管理员账号，ID：" + user.getId());
            }
            checkDataPermission(user);
        }
        userMapper.deleteBatchIds(validIds);
    }

    /**
     * 更新用户状态
     */
    @Override
    public void updateUserStatus(Long id, Integer status) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        if (status == null || (status != STATUS_DISABLED && status != STATUS_NORMAL)) {
            throw new IllegalArgumentException("状态参数错误");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new NoSuchElementException("用户不存在，ID：" + id);
        }
        if (ROLE_SUPER_ADMIN.equals(user.getRole()) && status == STATUS_DISABLED) {
            throw new SecurityException("不能禁用超级管理员账号");
        }
        checkDataPermission(user);

        user.setStatus(status);
        userMapper.updateById(user);
    }

    /**
     * 批量更新用户状态
     */
    @Override
    public void batchUpdateUserStatus(List<Long> ids, Integer status) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("请选择要操作的用户");
        }
        if (status == null || (status != STATUS_DISABLED && status != STATUS_NORMAL)) {
            throw new IllegalArgumentException("状态参数错误");
        }
        List<Long> validIds = ids.stream()
                .filter(Objects::nonNull)
                .filter(id -> id > 0)
                .distinct()
                .toList();
        if (validIds.isEmpty()) {
            throw new IllegalArgumentException("无有效用户ID");
        }

        List<User> users = userMapper.selectBatchIds(validIds);
        for (User user : users) {
            if (ROLE_SUPER_ADMIN.equals(user.getRole()) && status == STATUS_DISABLED) {
                throw new SecurityException("不能禁用超级管理员账号，ID：" + user.getId());
            }
            checkDataPermission(user);
        }

        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>()
                .in(User::getId, validIds)
                .set(User::getStatus, status);
        userMapper.update(null, wrapper);
    }

    /**
     * 重置用户密码
     */
    @Override
    public void resetPassword(Long id, String newPassword) {
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        if (!StringUtils.hasText(newPassword) || !PASSWORD_PATTERN.matcher(newPassword).matches()) {
            throw new IllegalArgumentException("密码需为8-20位，包含字母和数字");
        }
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new NoSuchElementException("用户不存在，ID：" + id);
        }
        checkDataPermission(user);

        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
    }

    /**
     * 更新用户兴趣标签
     */
    @Override
    public void updateUserInterests(Long userId, String interestTags) {
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new NoSuchElementException("用户不存在，ID：" + userId);
        }
        checkDataPermission(user);

        if (StringUtils.hasText(interestTags)) {
            user.setInterestTags(interestTags.trim());
            userMapper.updateById(user);
        }
    }

    /**
     * 导出用户列表
     */
    @Override
    public List<User> exportUserList(String username, String role, Integer status,
                                     String college, String major, String className,
                                     Integer minPoints, Integer maxPoints,
                                     LocalDate createTimeStart, LocalDate createTimeEnd) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new SecurityException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();
        if (!LIST_API_ALLOW_ROLES.contains(currentRole)) {
            throw new SecurityException("无权限导出用户列表");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        String currentCollege = currentUser.getCollegeName();

        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            wrapper.eq(User::getCollegeName, currentCollege);
        } else {
            if (StringUtils.hasText(college)) {
                wrapper.eq(User::getCollegeName, college);
            }
        }

        wrapper.like(StringUtils.hasText(username), User::getUsername, username)
                .eq(StringUtils.hasText(role), User::getRole, role)
                .eq(status != null, User::getStatus, status)
                .eq(StringUtils.hasText(major), User::getMajorName, major)
                .eq(StringUtils.hasText(className), User::getClassName, className)
                .ge(minPoints != null, User::getPoints, minPoints)
                .le(maxPoints != null, User::getPoints, maxPoints)
                .ge(createTimeStart != null, User::getCreateTime, LocalDateTime.of(createTimeStart, LocalTime.MIN))
                .le(createTimeEnd != null, User::getCreateTime, LocalDateTime.of(createTimeEnd, LocalTime.MAX))
                .orderByDesc(User::getCreateTime);

        return userMapper.selectList(wrapper);
    }

    // ==================== 私有工具方法 ====================

    /**
     * 校验数据操作权限
     */
    private void checkDataPermission(User targetUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new SecurityException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();

        if (ROLE_SUPER_ADMIN.equals(currentRole)) {
            return;
        }
        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            if (!Objects.equals(currentUser.getCollegeName(), targetUser.getCollegeName())) {
                throw new SecurityException("无权操作其他学院的用户");
            }
            return;
        }
        if (!Objects.equals(currentUser.getId(), targetUser.getId())) {
            throw new SecurityException("无权操作其他用户");
        }
    }

    /**
     * 校验更新用户的权限
     */
    private void checkUpdatePermission(User existing, User updateUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new SecurityException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();

        if (ROLE_SUPER_ADMIN.equals(existing.getRole()) && !ROLE_SUPER_ADMIN.equals(currentRole)) {
            throw new SecurityException("无权修改超级管理员信息");
        }
        String newRole = updateUser.getRole();
        if (StringUtils.hasText(newRole) && ROLE_SUPER_ADMIN.equals(newRole) && !ROLE_SUPER_ADMIN.equals(currentRole)) {
            throw new SecurityException("无权设置超级管理员角色");
        }
    }
}