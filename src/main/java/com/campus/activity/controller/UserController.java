package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.User;
import com.campus.activity.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

// 用户管理接口控制器（RESTful风格）
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {

    // 注入用户服务
    private final UserService userService;

    /**
     * 分页查询用户列表
     * 权限：仅学院管理员/超级管理员可访问
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int pageNum,    // 页码，默认1
            @RequestParam(defaultValue = "10") int pageSize, // 每页条数，默认10
            @RequestParam(required = false) String username, // 用户名（模糊查询）
            @RequestParam(required = false) String role,     // 角色
            @RequestParam(required = false) Integer status) { // 状态
        Page<User> page = userService.getUserList(pageNum, pageSize, username, role, status);
        return Result.success(PageResult.of(page)); // 转换为自定义分页结果返回
    }

    /**
     * 根据ID查询用户详情
     * 权限：本人/学院管理员/超级管理员
     */
    @GetMapping("/{id}")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<User> getUserById(@PathVariable Long id) { // 用户ID
        return Result.success(userService.getUserById(id));
    }

    /**
     * 创建新用户
     * 权限：仅学院管理员/超级管理员
     */
    @PostMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createUser(@RequestBody User user) { // 用户信息
        userService.createUser(user);
        return Result.success();
    }

    /**
     * 更新用户信息
     * 权限：本人/学院管理员/超级管理员
     */
    @PutMapping("/{id}")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id); // 确保更新的是指定ID的用户
        userService.updateUser(user);
        return Result.success();
    }

    /**
     * 删除用户
     * 权限：仅学院管理员/超级管理员
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }

    /**
     * 更新用户状态（启用/禁用）
     * 权限：仅学院管理员/超级管理员
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) { // 状态：0禁用/1正常
        userService.updateUserStatus(id, status);
        return Result.success();
    }

    /**
     * 重置用户密码
     * 权限：仅学院管理员/超级管理员
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordRequest request) {
        userService.resetPassword(id, request.getNewPassword());
        return Result.success();
    }

    /**
     * 更新用户兴趣标签
     * 权限：本人/学院管理员/超级管理员
     */
    @PutMapping("/{id}/interests")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUserInterests(@PathVariable Long id,
                                            @RequestBody InterestRequest request) { // 兴趣标签（JSON格式）
        userService.updateUserInterests(id, request.getInterestTags());
        return Result.success();
    }

    /**
     * 上传用户头像
     * 权限：本人/学院管理员/超级管理员
     */
    @PostMapping("/{id}/avatar")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<String> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        // 校验文件非空
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要上传的头像文件");
        }
        // 校验文件类型为图片
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("仅支持上传图片类型文件");
        }

        // 获取文件后缀名
        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int idx = originalName.lastIndexOf('.');
        if (idx >= 0) {
            ext = originalName.substring(idx);
        }

        // 生成唯一文件名（避免重复）
        String filename = UUID.randomUUID() + ext;
        // 构建头像存储目录
        String baseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatars";
        File dir = new File(baseDir);
        // 创建目录（不存在时）
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("创建上传目录失败");
        }

        // 保存文件到本地
        File dest = new File(dir, filename);
        file.transferTo(dest);

        // 更新用户头像地址
        User user = new User();
        user.setId(id);
        user.setAvatar("/uploads/avatars/" + filename); // 存储访问路径
        userService.updateUser(user);

        return Result.success(user.getAvatar()); // 返回头像访问路径
    }

    // 兴趣标签请求参数封装
    @Data
    static class InterestRequest {
        private String interestTags;
    }

    // 密码重置请求参数封装
    @Data
    static class PasswordRequest {
        private String newPassword;
    }
}