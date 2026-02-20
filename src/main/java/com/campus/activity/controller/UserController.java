package com.campus.activity.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.User;
import com.campus.activity.service.UserService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 用户管理控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@CrossOrigin(originPatterns = "*", allowedHeaders = "*", methods = {
        RequestMethod.GET, RequestMethod.POST, RequestMethod.PUT, RequestMethod.DELETE
})
public class UserController {

    private final UserService userService;

    /**
     * 获取当前登录用户ID
     */
    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return null;
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof User) {
            return ((User) principal).getId();
        }
        return null;
    }

    /**
     * ✅ 修复：判断是否为毕业生（根据班级名称）
     * 规则：
     * 1. 班级名称包含224开头（22级）即为毕业生，如：商英2241
     * 2. 班级名称包含243或247开头（24级）即为毕业生，如：软件2432、软件2471
     */
    private boolean isGraduate(String className) {
        if (className == null || className.isEmpty()) {
            return false;
        }

        // 匹配224（22级）、243（24级）、247（24级）开头的班级编号
        Pattern pattern = Pattern.compile("(224|243|247)\\d*");
        Matcher matcher = pattern.matcher(className.trim());

        return matcher.find();
    }

    /**
     * 辅助方法：获取角色中文名称
     */
    private String getRoleText(String role) {
        if (role == null) return "";
        switch (role) {
            case "STUDENT": return "学生";
            case "COLLEGE_ADMIN": return "院系管理员";
            case "ORGANIZER": return "活动负责人";
            case "SUPER_ADMIN": return "超级管理员";
            default: return role;
        }
    }

    /**
     * 辅助方法：判断是否应显示组织信息（学院/专业/班级）
     * 仅学生和院系管理员显示具体名称，其他角色返回 "-"
     */
    private String getOrgInfoDisplay(String role, String value) {
        if ("STUDENT".equals(role) || "COLLEGE_ADMIN".equals(role)) {
            return value == null ? "-" : value;
        }
        return "-";
    }

    /**
     * 辅助方法：判断是否应显示活动分
     * 仅学生显示分数，其他角色返回 "-"
     */
    private String getPointsDisplay(String role, Integer points) {
        if ("STUDENT".equals(role)) {
            return points == null ? "0" : String.valueOf(points);
        }
        return "-";
    }

    /**
     * 分页查询用户列表
     */
    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<PageResult<User>> getUserList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isGraduate,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) Integer minPoints,
            @RequestParam(required = false) Integer maxPoints,
            @RequestParam(required = false) LocalDate createTimeStart,
            @RequestParam(required = false) LocalDate createTimeEnd) {
        try {
            Page<User> page = userService.getUserList(
                    pageNum, pageSize, username, role, status,
                    college, major, className, minPoints, maxPoints,
                    createTimeStart, createTimeEnd
            );

            // 毕业生筛选逻辑（后端二次过滤）- 按班级名称判断
            List<User> records = page.getRecords();
            if (isGraduate != null) {
                records = records.stream()
                        .filter(user -> {
                            // 非学生角色不参与毕业生筛选
                            if (!"STUDENT".equals(user.getRole())) {
                                return !isGraduate;
                            }
                            // 按班级名称判断
                            return isGraduate(user.getClassName()) == isGraduate;
                        })
                        .collect(Collectors.toList());
                page.setRecords(records);
                page.setTotal(records.size());
            }

            return Result.success(PageResult.of(page));
        } catch (Exception e) {
            log.error("分页查询用户列表失败", e);
            return Result.error("查询用户列表失败：" + e.getMessage());
        }
    }

    /**
     * 根据ID查询用户详情
     */
    @GetMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN') or @userController.isCurrentUser(#id)")
    public Result<User> getUserById(@PathVariable Long id) {
        try {
            if (!isAdmin() && !id.equals(getCurrentUserId())) {
                return Result.error("无权查看其他用户信息");
            }
            User user = userService.getUserById(id);
            if (user == null) {
                return Result.error("未找到该用户");
            }
            return Result.success(user);
        } catch (Exception e) {
            log.error("查询用户详情失败，ID：{}", id, e);
            return Result.error("查询用户失败：" + e.getMessage());
        }
    }

    /**
     * 创建新用户
     */
    @PostMapping
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> createUser(@RequestBody User user) {
        try {
            log.info("【创建用户】接收数据：username={}, role={}, collegeId={}, majorId={}, classId={}",
                    user.getUsername(), user.getRole(), user.getCollegeId(), user.getMajorId(), user.getClassId());

            if (user == null || user.getUsername() == null || user.getUsername().trim().isEmpty()) {
                return Result.error("用户名不能为空");
            }

            userService.createUser(user);
            log.info("【创建用户】成功：username={}", user.getUsername());
            return Result.success();
        } catch (Exception e) {
            log.error("创建用户失败", e);
            return Result.error("创建用户失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN') or @userController.isCurrentUser(#id)")
    public Result<Void> updateUser(@PathVariable Long id, @RequestBody User user) {
        try {
            if (!isAdmin() && !id.equals(getCurrentUserId())) {
                return Result.error("无权修改其他用户信息");
            }
            if (user == null) {
                return Result.error("用户信息不能为空");
            }
            user.setId(id);
            userService.updateUser(user);

            log.info("【更新用户】成功：id={}", id);
            return Result.success();
        } catch (Exception e) {
            log.error("更新用户失败，ID：{}", id, e);
            return Result.error("更新用户失败：" + e.getMessage());
        }
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> deleteUser(@PathVariable Long id) {
        try {
            userService.deleteUser(id);
            return Result.success();
        } catch (Exception e) {
            log.error("删除用户失败，ID：{}", id, e);
            return Result.error("删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 批量删除用户
     */
    @DeleteMapping("/batch")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> batchDeleteUser(@RequestBody List<Long> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要删除的用户");
            }
            userService.batchDeleteUser(ids);
            return Result.success();
        } catch (Exception e) {
            log.error("批量删除用户失败", e);
            return Result.error("批量删除用户失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户状态
     */
    @PutMapping("/{id}/status")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        try {
            if (status == null || (status != 0 && status != 1)) {
                return Result.error("状态值只能是0（禁用）或1（正常）");
            }
            userService.updateUserStatus(id, status);
            return Result.success();
        } catch (Exception e) {
            log.error("更新用户状态失败，ID：{}", id, e);
            return Result.error("更新用户状态失败：" + e.getMessage());
        }
    }

    /**
     * 批量更新用户状态
     */
    @PutMapping("/batch/status")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> batchUpdateUserStatus(
            @RequestParam Integer status,
            @RequestBody List<Long> ids) {
        try {
            if (ids == null || ids.isEmpty()) {
                return Result.error("请选择要操作的用户");
            }
            if (status == null || (status != 0 && status != 1)) {
                return Result.error("状态值只能是0（禁用）或1（正常）");
            }
            userService.batchUpdateUserStatus(ids, status);
            return Result.success();
        } catch (Exception e) {
            log.error("批量更新用户状态失败", e);
            return Result.error("批量更新用户状态失败：" + e.getMessage());
        }
    }

    /**
     * 重置用户密码
     */
    @PutMapping("/{id}/password")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public Result<Void> resetPassword(@PathVariable Long id, @RequestBody PasswordRequest request) {
        try {
            if (request == null || request.getNewPassword() == null || request.getNewPassword().length() < 6) {
                return Result.error("密码长度不能少于6位");
            }
            userService.resetPassword(id, request.getNewPassword());
            return Result.success();
        } catch (Exception e) {
            log.error("重置用户密码失败，ID：{}", id, e);
            return Result.error("重置密码失败：" + e.getMessage());
        }
    }

    /**
     * 更新用户兴趣标签
     */
    @PutMapping("/{id}/interests")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN') or @userController.isCurrentUser(#id)")
    public Result<Void> updateUserInterests(@PathVariable Long id,
                                            @RequestBody InterestRequest request) {
        try {
            if (!isAdmin() && !id.equals(getCurrentUserId())) {
                return Result.error("无权修改其他用户信息");
            }
            if (request == null) {
                return Result.error("兴趣标签不能为空");
            }
            userService.updateUserInterests(id, request.getInterestTags());
            return Result.success();
        } catch (Exception e) {
            log.error("更新用户兴趣标签失败，ID：{}", id, e);
            return Result.error("更新兴趣标签失败：" + e.getMessage());
        }
    }

    /**
     * ✅ 核心修改：上传用户头像
     * 1. 保存到 src/main/resources/public/images/avatar/ (编译后在 classpath:/public/images/avatar/)
     * 2. 数据库存储路径为 /images/avatar/filename.png，直接匹配前端静态资源映射
     */
    @PostMapping("/{id}/avatar")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN') or @userController.isCurrentUser(#id)")
    public Result<String> uploadAvatar(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        try {
            if (!isAdmin() && !id.equals(getCurrentUserId())) {
                return Result.error("无权上传其他用户头像");
            }

            if (file == null || file.isEmpty()) {
                return Result.error("请选择要上传的头像文件");
            }

            String contentType = file.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                return Result.error("仅支持上传图片类型文件");
            }

            long fileSize = file.getSize();
            if (fileSize > 2 * 1024 * 1024) {
                return Result.error("文件大小不能超过2MB");
            }

            String originalName = file.getOriginalFilename() == null ? "" : file.getOriginalFilename();
            String ext = "";
            int idx = originalName.lastIndexOf('.');
            if (idx >= 0) {
                ext = originalName.substring(idx);
            }

            String filename = UUID.randomUUID() + ext;

            // ✅ 修改：目标目录改为 resources/public/images/avatar
            // 在开发环境中，这通常对应 src/main/resources/public/images/avatar
            // 在打包后的 jar 中，这需要特殊处理（见下方注释），但通常建议外部化上传目录
            // 为了适配你的前端 /images/avatar 路径，我们这里假设是开发环境或 exploded war

            // 方案 A (推荐用于开发/简单部署): 直接写入 target/classes/public/images/avatar (会被重启清除)
            // 方案 B (生产环境推荐): 写入外部目录，并配置 Spring ResourceHandler 映射到 /images/avatar
            // 鉴于你之前的配置是 classpath:/public/images/，这里我们尝试写入 classpath 对应的物理路径

            String baseDir = System.getProperty("user.dir") + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "public" + File.separator + "images" + File.separator + "avatar";

            // 如果 src 目录不存在（例如直接运行 jar），则尝试使用当前工作目录下的 public/images/avatar
            File dir = new File(baseDir);
            if (!dir.exists()) {
                baseDir = System.getProperty("user.dir") + File.separator + "public" + File.separator + "images" + File.separator + "avatar";
                dir = new File(baseDir);
            }

            if (!dir.exists() && !dir.mkdirs()) {
                log.error("创建上传目录失败：{}", dir.getAbsolutePath());
                return Result.error("创建上传目录失败");
            }

            File dest = new File(dir, filename);
            file.transferTo(dest);

            User user = new User();
            user.setId(id);

            // ✅ 修改：直接生成 /images/avatar/filename 路径
            // 这样前端 getAvatarUrl() 不需要做任何转换，直接就能访问
            String avatarUrl = "/images/avatar/" + filename;
            user.setAvatar(avatarUrl);
            userService.updateUser(user);

            log.info("头像上传成功：{}, 路径：{}", filename, avatarUrl);
            return Result.success(avatarUrl);
        } catch (Exception e) {
            log.error("上传用户头像失败，ID：{}", id, e);
            return Result.error("上传头像失败：" + e.getMessage());
        }
    }

    /**
     * ✅ 优化：导出用户数据
     * 1. 角色列显示中文
     * 2. 管理员的学院/专业/班级/活动分显示为 "-"
     * 3. 毕业生列使用班级名称规则（224/243/247）
     */
    @GetMapping("/export")
    @PreAuthorize("hasAnyAuthority('ROLE_COLLEGE_ADMIN','ROLE_SUPER_ADMIN')")
    public void exportUserList(
            HttpServletResponse response,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String role,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Boolean isGraduate,
            @RequestParam(required = false) String college,
            @RequestParam(required = false) String major,
            @RequestParam(required = false) String className,
            @RequestParam(required = false) Integer minPoints,
            @RequestParam(required = false) Integer maxPoints,
            @RequestParam(required = false) LocalDate createTimeStart,
            @RequestParam(required = false) LocalDate createTimeEnd) {
        try {
            List<User> userList = userService.exportUserList(
                    username, role, status, college, major, className,
                    minPoints, maxPoints, createTimeStart, createTimeEnd
            );

            // 毕业生筛选逻辑 - 按班级名称判断
            if (isGraduate != null) {
                userList = userList.stream()
                        .filter(user -> {
                            if (!"STUDENT".equals(user.getRole())) {
                                return !isGraduate;
                            }
                            // 按班级名称判断
                            return isGraduate(user.getClassName()) == isGraduate;
                        })
                        .collect(Collectors.toList());
            }

            Workbook workbook = new XSSFWorkbook();
            Sheet sheet = workbook.createSheet("用户列表");

            Row headerRow = sheet.createRow(0);
            String[] headers = {
                    "ID", "用户名", "昵称", "手机号", "邮箱", "学院", "专业", "班级",
                    "学号", "活动分", "角色", "状态", "是否新用户", "毕业生", "创建时间"
            };

            // 设置表头样式
            CellStyle headerStyle = workbook.createCellStyle();
            Font headerFont = workbook.createFont();
            headerFont.setBold(true);
            headerStyle.setFont(headerFont);

            for (int i = 0; i < headers.length; i++) {
                Cell cell = headerRow.createCell(i);
                cell.setCellValue(headers[i]);
                cell.setCellStyle(headerStyle);
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

            for (int i = 0; i < userList.size(); i++) {
                User user = userList.get(i);
                Row dataRow = sheet.createRow(i + 1);
                String userRole = user.getRole();

                // ID
                dataRow.createCell(0).setCellValue(user.getId() == null ? "" : user.getId().toString());
                // 用户名
                dataRow.createCell(1).setCellValue(user.getUsername() == null ? "" : user.getUsername());
                // 昵称
                dataRow.createCell(2).setCellValue(user.getNickname() == null ? "" : user.getNickname());
                // 手机号
                dataRow.createCell(3).setCellValue(user.getPhone() == null ? "" : user.getPhone());
                // 邮箱
                dataRow.createCell(4).setCellValue(user.getEmail() == null ? "" : user.getEmail());

                // ✅ 学院：非学生/院系管理员显示 "-"
                dataRow.createCell(5).setCellValue(getOrgInfoDisplay(userRole, user.getCollegeName()));
                // ✅ 专业：非学生/院系管理员显示 "-"
                dataRow.createCell(6).setCellValue(getOrgInfoDisplay(userRole, user.getMajorName()));
                // ✅ 班级：非学生/院系管理员显示 "-"
                dataRow.createCell(7).setCellValue(getOrgInfoDisplay(userRole, user.getClassName()));

                // 学号
                dataRow.createCell(8).setCellValue(user.getStudentNo() == null ? "" : user.getStudentNo());

                // ✅ 活动分：非学生显示 "-"
                dataRow.createCell(9).setCellValue(getPointsDisplay(userRole, user.getPoints()));

                // ✅ 角色：显示中文
                dataRow.createCell(10).setCellValue(getRoleText(userRole));

                // 状态
                dataRow.createCell(11).setCellValue(user.getStatus() == 1 ? "正常" : "禁用");
                // 新用户
                dataRow.createCell(12).setCellValue(Boolean.TRUE.equals(user.getNewUser()) ? "是" : "否");

                // ✅ 毕业生：使用班级名称规则（224/243/247）
                boolean isGrad = isGraduate(user.getClassName());
                dataRow.createCell(13).setCellValue(isGrad ? "是" : "否");

                // 创建时间
                dataRow.createCell(14).setCellValue(
                        user.getCreateTime() == null ? "" : user.getCreateTime().format(formatter)
                );
            }

            // 设置响应头
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("UTF-8");
            String fileName = URLEncoder.encode("用户列表_" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss")), "UTF-8");
            response.setHeader("Content-Disposition", "attachment; filename=" + fileName + ".xlsx");

            OutputStream outputStream = response.getOutputStream();
            workbook.write(outputStream);
            outputStream.flush();
            outputStream.close();
            workbook.close();
        } catch (Exception e) {
            log.error("导出用户数据失败", e);
            response.setContentType("application/json;charset=UTF-8");
            try {
                response.getWriter().write(Result.error("导出用户数据失败：" + e.getMessage()).toString());
            } catch (IOException ex) {
                log.error("响应导出失败信息失败", ex);
            }
        }
    }

    // ==================== 权限辅助方法 ====================

    public boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null) return false;
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_COLLEGE_ADMIN")
                        || a.getAuthority().equals("ROLE_SUPER_ADMIN"));
    }

    public boolean isCurrentUser(Long userId) {
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(userId);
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