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

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
public class UserController {
    
    private final UserService userService;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status) {
        Page<User> page = userService.getUserList(pageNum, pageSize, username, role, status);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/{id}")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<User> getUserById(@PathVariable Long id) {
        return Result.success(userService.getUserById(id));
    }
    
    @PostMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> createUser(@RequestBody User user) {
        userService.createUser(user);
        return Result.success();
    }
    
    @PutMapping("/{id}")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return Result.success();
    }
    
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success();
    }
    
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordRequest request) {
        userService.resetPassword(id, request.getNewPassword());
        return Result.success();
    }
    
    @PutMapping("/{id}/interests")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> updateUserInterests(@PathVariable Long id, 
                                            @RequestBody InterestRequest request) {
        userService.updateUserInterests(id, request.getInterestTags());
        return Result.success();
    }

    @PostMapping("/{id}/avatar")
    @PreAuthorize("#id == principal.id or hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<String> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new RuntimeException("请选择要上传的头像文件");
        }
        String contentType = file.getContentType();
        if (contentType == null || !contentType.startsWith("image/")) {
            throw new RuntimeException("仅支持上传图片类型文件");
        }

        String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
        String ext = "";
        int idx = originalName.lastIndexOf('.');
        if (idx >= 0) {
            ext = originalName.substring(idx);
        }

        String filename = UUID.randomUUID() + ext;
        String baseDir = System.getProperty("user.dir") + File.separator + "uploads" + File.separator + "avatars";
        File dir = new File(baseDir);
        if (!dir.exists() && !dir.mkdirs()) {
            throw new RuntimeException("创建上传目录失败");
        }

        File dest = new File(dir, filename);
        file.transferTo(dest);

        User user = new User();
        user.setId(id);
        user.setAvatar("/uploads/avatars/" + filename);
        userService.updateUser(user);

        return Result.success(user.getAvatar());
    }
    
    @Data
    static class InterestRequest {
        private String interestTags;
    }
    
    @Data
    static class PasswordRequest {
        private String newPassword;
    }
}
