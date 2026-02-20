package com.campus.activity.service.lmpl; // 注意：你原代码是lmpl，修正为impl！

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
import java.util.Arrays;
import java.util.List;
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

    // 合法角色列表
    private static final List<String> VALID_ROLES = Arrays.asList(
            ROLE_STUDENT, ROLE_ORGANIZER, ROLE_COLLEGE_ADMIN, ROLE_SUPER_ADMIN
    );
    // 密码复杂度正则：8-20位，包含字母+数字
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[a-zA-Z])(?=.*\\d).{8,20}$");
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
        if (pageNum < 1 || pageSize < 1 || pageSize > 100) {
            throw new IllegalArgumentException("页码需≥1，每页条数需在1-100之间");
        }

        // 2. 操作权限校验：仅允许超级管理员/院系管理员调用
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new RuntimeException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();
        if (!LIST_API_ALLOW_ROLES.contains(currentRole)) {
            throw new RuntimeException("无权限访问用户列表");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        String currentCollege = currentUser.getCollege();

        // 3. 数据权限控制：院系管理员仅能查看本院系数据
        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            // 校验筛选的院系是否与当前管理员所属院系一致
            String targetCollegeName = convertCollegeCodeToName(college);
            if (StringUtils.hasText(targetCollegeName) && !targetCollegeName.equals(currentCollege)) {
                throw new RuntimeException("无权查看其他学院的用户数据");
            }
            // 默认筛选当前管理员所属院系
            wrapper.eq(User::getCollege, currentCollege);
        } else {
            // 超级管理员：支持院系筛选（编码/名称转换）
            if (StringUtils.hasText(college)) {
                String collegeName = convertCollegeCodeToName(college);
                if (StringUtils.hasText(collegeName)) {
                    wrapper.eq(User::getCollege, collegeName);
                }
            }
        }

        // 4. 通用筛选条件（新增班级/创建时间）
        // 用户名模糊查询
        if (StringUtils.hasText(username)) {
            wrapper.like(User::getUsername, username.trim());
        }
        // 角色筛选（校验合法性）
        if (StringUtils.hasText(role)) {
            if (!VALID_ROLES.contains(role)) {
                throw new RuntimeException("无效的角色参数: " + role);
            }
            wrapper.eq(User::getRole, role);
        }
        // 状态筛选（校验合法性）
        if (status != null) {
            if (status != STATUS_DISABLED && status != STATUS_NORMAL) {
                throw new RuntimeException("状态参数仅支持0(禁用)或1(正常)");
            }
            wrapper.eq(User::getStatus, status);
        }
        // 专业筛选（编码/名称转换）
        if (StringUtils.hasText(major)) {
            String majorName = convertMajorCodeToName(major);
            if (StringUtils.hasText(majorName)) {
                wrapper.eq(User::getMajor, majorName);
            }
        }
        // 新增：班级筛选
        if (StringUtils.hasText(className)) {
            wrapper.eq(User::getClassName, className.trim());
        }
        // 活动分范围筛选（校验合法性）
        if (minPoints != null) {
            if (minPoints < 0 || minPoints > 100) {
                throw new RuntimeException("最低活动分需在0-100之间");
            }
            wrapper.ge(User::getPoints, minPoints);
        }
        if (maxPoints != null) {
            if (maxPoints < 0 || maxPoints > 100) {
                throw new RuntimeException("最高活动分需在0-100之间");
            }
            wrapper.le(User::getPoints, maxPoints);
        }
        // 活动分范围交叉校验
        if (minPoints != null && maxPoints != null && minPoints > maxPoints) {
            throw new RuntimeException("最低活动分不能大于最高活动分");
        }
        // 新增：创建时间范围筛选
        if (createTimeStart != null) {
            wrapper.ge(User::getCreateTime, LocalDateTime.of(createTimeStart, LocalTime.MIN));
        }
        if (createTimeEnd != null) {
            wrapper.le(User::getCreateTime, LocalDateTime.of(createTimeEnd, LocalTime.MAX));
        }

        // 5. 排序：按创建时间降序
        wrapper.orderByDesc(User::getCreateTime);

        log.info("查询用户列表：页码{}，每页{}条，筛选条件：用户名={}, 角色={}, 状态={}, 院系={}, 专业={}, 班级={}, 活动分范围={}-{}, 创建时间={}至{}",
                pageNum, pageSize, username, role, status, college, major, className, minPoints, maxPoints,
                createTimeStart, createTimeEnd);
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
            throw new RuntimeException("用户不存在");
        }
        // 数据权限：普通用户仅能查询自己，管理员可查本院系/全部
        checkDataPermission(user);
        return user;
    }

    /**
     * 创建用户
     */
    @Override
    public void createUser(User user) {
        // 1. 非空校验
        if (user == null || !StringUtils.hasText(user.getUsername()) || !StringUtils.hasText(user.getPassword())) {
            throw new IllegalArgumentException("用户名和密码不能为空");
        }
        // 2. 用户名重复校验
        User existUser = userMapper.selectOne(
                new LambdaQueryWrapper<User>().eq(User::getUsername, user.getUsername().trim())
        );
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }
        // 3. 角色合法性校验
        String role = user.getRole();
        if (!StringUtils.hasText(role)) {
            user.setRole(ROLE_STUDENT); // 默认学生角色
        } else if (!VALID_ROLES.contains(role)) {
            throw new RuntimeException("无效的角色：" + role);
        }
        // 4. 密码加密（校验复杂度）
        String rawPassword = user.getPassword().trim();
        if (!PASSWORD_PATTERN.matcher(rawPassword).matches()) {
            throw new RuntimeException("密码需为8-20位，包含字母和数字");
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
            user.setPoints(0);
        }
        // 6. 插入数据库
        log.info("创建用户：用户名={}, 角色={}, 院系={}, 班级={}",
                user.getUsername(), user.getRole(), user.getCollege(), user.getClassName());
        userMapper.insert(user);
    }

    /**
     * 更新用户信息（包含班级字段）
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
            throw new RuntimeException("用户不存在");
        }
        // 3. 权限校验：禁止普通用户修改超级管理员信息，禁止非超级管理员修改角色为超级管理员
        checkUpdatePermission(existing, user);

        // 4. 字段更新（仅更新非空字段，新增班级）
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
        if (StringUtils.hasText(user.getCollege())) {
            existing.setCollege(user.getCollege().trim());
        }
        if (StringUtils.hasText(user.getMajor())) {
            existing.setMajor(user.getMajor().trim());
        }
        // 新增：班级更新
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
            if (user.getPoints() < 0 || user.getPoints() > 100) {
                throw new RuntimeException("活动分需在0-100之间");
            }
            existing.setPoints(user.getPoints());
        }
        if (StringUtils.hasText(user.getInterestTags())) {
            existing.setInterestTags(user.getInterestTags().trim());
        }
        // 角色更新（校验合法性）
        if (StringUtils.hasText(user.getRole())) {
            if (!VALID_ROLES.contains(user.getRole())) {
                throw new RuntimeException("无效的角色：" + user.getRole());
            }
            existing.setRole(user.getRole());
        }
        // 状态更新（校验合法性）
        if (user.getStatus() != null) {
            if (user.getStatus() != STATUS_DISABLED && user.getStatus() != STATUS_NORMAL) {
                throw new RuntimeException("状态仅支持0(禁用)或1(正常)");
            }
            existing.setStatus(user.getStatus());
        }

        log.info("更新用户信息：ID={}, 用户名={}, 班级={}",
                user.getId(), existing.getUsername(), existing.getClassName());
        userMapper.updateById(existing);
    }

    /**
     * 删除用户
     */
    @Override
    public void deleteUser(Long id) {
        // 1. 非空校验
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        // 2. 存在性校验
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 3. 权限校验：禁止删除超级管理员
        if (ROLE_SUPER_ADMIN.equals(user.getRole())) {
            throw new RuntimeException("不能删除超级管理员账号");
        }
        // 4. 数据权限校验
        checkDataPermission(user);

        log.info("删除用户：ID={}, 用户名={}", id, user.getUsername());
        userMapper.deleteById(id);
    }

    /**
     * 批量删除用户（新增）
     */
    @Override
    public void batchDeleteUser(List<Long> ids) {
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("请选择要删除的用户");
        }
        // 校验：禁止删除超级管理员
        List<User> users = userMapper.selectBatchIds(ids);
        for (User user : users) {
            if (ROLE_SUPER_ADMIN.equals(user.getRole())) {
                throw new RuntimeException("不能删除超级管理员账号");
            }
            // 数据权限校验
            checkDataPermission(user);
        }
        log.info("批量删除用户：ID列表={}", ids);
        userMapper.deleteBatchIds(ids);
    }

    /**
     * 更新用户状态
     */
    @Override
    public void updateUserStatus(Long id, Integer status) {
        // 1. 非空/合法性校验
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        if (status == null || (status != STATUS_DISABLED && status != STATUS_NORMAL)) {
            throw new RuntimeException("状态仅支持0(禁用)或1(正常)");
        }
        // 2. 存在性校验
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 3. 权限校验：禁止禁用超级管理员
        if (ROLE_SUPER_ADMIN.equals(user.getRole()) && status == STATUS_DISABLED) {
            throw new RuntimeException("不能禁用超级管理员账号");
        }
        // 4. 数据权限校验
        checkDataPermission(user);

        user.setStatus(status);
        log.info("更新用户状态：ID={}, 用户名={}, 新状态={}", id, user.getUsername(), status);
        userMapper.updateById(user);
    }

    /**
     * 批量更新用户状态（新增）
     */
    @Override
    public void batchUpdateUserStatus(List<Long> ids, Integer status) {
        // 1. 非空校验
        if (ids == null || ids.isEmpty()) {
            throw new IllegalArgumentException("请选择要操作的用户");
        }
        if (status == null || (status != STATUS_DISABLED && status != STATUS_NORMAL)) {
            throw new RuntimeException("状态仅支持0(禁用)或1(正常)");
        }
        // 2. 校验：禁止禁用超级管理员
        List<User> users = userMapper.selectBatchIds(ids);
        for (User user : users) {
            if (ROLE_SUPER_ADMIN.equals(user.getRole()) && status == STATUS_DISABLED) {
                throw new RuntimeException("不能禁用超级管理员账号");
            }
            // 数据权限校验
            checkDataPermission(user);
        }
        // 3. 批量更新
        LambdaUpdateWrapper<User> wrapper = new LambdaUpdateWrapper<User>()
                .in(User::getId, ids)
                .set(User::getStatus, status);
        log.info("批量更新用户状态：ID列表={}, 目标状态={}", ids, status);
        userMapper.update(null, wrapper);
    }

    /**
     * 重置用户密码
     */
    @Override
    public void resetPassword(Long id, String newPassword) {
        // 1. 非空/合法性校验
        if (id == null || id <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        if (!StringUtils.hasText(newPassword) || !PASSWORD_PATTERN.matcher(newPassword).matches()) {
            throw new RuntimeException("密码需为8-20位，包含字母和数字");
        }
        // 2. 存在性校验
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 3. 数据权限校验
        checkDataPermission(user);

        user.setPassword(passwordEncoder.encode(newPassword));
        log.info("重置用户密码：ID={}, 用户名={}", id, user.getUsername());
        userMapper.updateById(user);
    }

    /**
     * 更新用户兴趣标签
     */
    @Override
    public void updateUserInterests(Long userId, String interestTags) {
        // 1. 非空校验
        if (userId == null || userId <= 0) {
            throw new IllegalArgumentException("用户ID需大于0");
        }
        // 2. 存在性校验
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }
        // 3. 数据权限校验（仅能修改自己/本院系用户）
        checkDataPermission(user);

        if (StringUtils.hasText(interestTags)) {
            user.setInterestTags(interestTags.trim());
            log.info("更新用户兴趣标签：ID={}, 标签={}", userId, interestTags);
            userMapper.updateById(user);
        }
    }

    /**
     * 导出用户列表（新增）
     */
    @Override
    public List<User> exportUserList(String username, String role, Integer status,
                                     String college, String major, String className,
                                     Integer minPoints, Integer maxPoints,
                                     LocalDate createTimeStart, LocalDate createTimeEnd) {
        // 1. 权限校验
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new RuntimeException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();
        if (!LIST_API_ALLOW_ROLES.contains(currentRole)) {
            throw new RuntimeException("无权限导出用户列表");
        }

        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        String currentCollege = currentUser.getCollege();

        // 2. 数据权限控制
        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            wrapper.eq(User::getCollege, currentCollege);
        } else {
            if (StringUtils.hasText(college)) {
                String collegeName = convertCollegeCodeToName(college);
                if (StringUtils.hasText(collegeName)) {
                    wrapper.eq(User::getCollege, collegeName);
                }
            }
        }

        // 3. 筛选条件（与分页查询一致）
        wrapper.like(StringUtils.hasText(username), User::getUsername, username)
                .eq(StringUtils.hasText(role), User::getRole, role)
                .eq(status != null, User::getStatus, status)
                .eq(StringUtils.hasText(major), User::getMajor, convertMajorCodeToName(major))
                .eq(StringUtils.hasText(className), User::getClassName, className)
                .ge(minPoints != null, User::getPoints, minPoints)
                .le(maxPoints != null, User::getPoints, maxPoints)
                .ge(createTimeStart != null, User::getCreateTime, LocalDateTime.of(createTimeStart, LocalTime.MIN))
                .le(createTimeEnd != null, User::getCreateTime, LocalDateTime.of(createTimeEnd, LocalTime.MAX))
                .orderByDesc(User::getCreateTime);

        log.info("导出用户列表：筛选条件-用户名={}, 角色={}, 班级={}, 创建时间={}至{}",
                username, role, className, createTimeStart, createTimeEnd);
        return userMapper.selectList(wrapper);
    }

    // ==================== 私有工具方法 ====================

    /**
     * 校验数据操作权限：
     * - 超级管理员：无限制
     * - 院系管理员：仅能操作本院系用户
     * - 普通用户：仅能操作自己
     */
    private void checkDataPermission(User targetUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof User)) {
            throw new RuntimeException("未登录或登录信息失效");
        }
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();

        // 超级管理员：无限制
        if (ROLE_SUPER_ADMIN.equals(currentRole)) {
            return;
        }
        // 院系管理员：仅能操作本院系用户
        if (ROLE_COLLEGE_ADMIN.equals(currentRole)) {
            if (!currentUser.getCollege().equals(targetUser.getCollege())) {
                throw new RuntimeException("无权操作其他学院的用户");
            }
            return;
        }
        // 普通用户（学生/组织者）：仅能操作自己
        if (!currentUser.getId().equals(targetUser.getId())) {
            throw new RuntimeException("无权操作其他用户");
        }
    }

    /**
     * 校验更新用户的权限（禁止修改超级管理员/非法修改角色）
     */
    private void checkUpdatePermission(User existing, User updateUser) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User currentUser = (User) authentication.getPrincipal();
        String currentRole = currentUser.getRole();

        // 禁止非超级管理员修改超级管理员信息
        if (ROLE_SUPER_ADMIN.equals(existing.getRole()) && !ROLE_SUPER_ADMIN.equals(currentRole)) {
            throw new RuntimeException("无权修改超级管理员信息");
        }
        // 禁止非超级管理员将用户角色改为超级管理员
        String newRole = updateUser.getRole();
        if (StringUtils.hasText(newRole) && ROLE_SUPER_ADMIN.equals(newRole) && !ROLE_SUPER_ADMIN.equals(currentRole)) {
            throw new RuntimeException("无权设置超级管理员角色");
        }
    }

    /**
     * 院系编码转名称
     */
    private String convertCollegeCodeToName(String collegeCode) {
        if (!StringUtils.hasText(collegeCode)) {
            return null;
        }
        String code = collegeCode.trim().toUpperCase();
        // 已是名称则直接返回
        if (code.contains("学院")) {
            return code;
        }
        // 编码映射（补充数据库中存在的院系）
        switch (code) {
            case "MECHANICAL": return "机械工程学院";
            case "ELECTRICAL": return "电气工程学院";
            case "ELECTRONIC_INFO": return "电子信息工程学院/集成电路学院";
            case "AVIATION": return "航空工程学院";
            case "TRAFFIC": return "交通工程学院";
            case "COMPUTER_SOFTWARE": return "计算机与软件学院";
            case "ECONOMIC_MANAGEMENT": return "经济管理学院";
            case "BUSINESS_TRADE": return "商务贸易学院";
            default: return null;
        }
    }

    /**
     * 专业编码转名称（补充数据库中存在的专业）
     */
    private String convertMajorCodeToName(String majorCode) {
        if (!StringUtils.hasText(majorCode)) {
            return null;
        }
        String code = majorCode.trim().toUpperCase();
        // 已是名称则直接返回
        if (code.contains("工程") || code.contains("技术") || code.contains("管理")) {
            return code;
        }
        // 编码映射（覆盖数据库中所有专业）
        switch (code) {
            // 交通工程学院
            case "AUTO_SERVICE": return "汽车服务工程技术";
            case "URBAN_RAIL_EQUIPMENT": return "城市轨道交通设备与控制技术";
            case "NEW_ENERGY_AUTO": return "新能源汽车工程技术";
            case "URBAN_RAIL_SIGNAL": return "城市轨道交通信号与控制技术";
            // 计算机与软件学院
            case "SOFTWARE_ENGINEERING": return "软件工程技术";
            case "NETWORK_ENGINEERING": return "网络工程技术";
            case "AI_ENGINEERING": return "人工智能工程技术";
            case "BIG_DATA_ENGINEERING": return "大数据工程技术";
            // 经济管理学院
            case "CONSTRUCTION_MANAGEMENT": return "建设工程管理";
            // 商务贸易学院
            case "INTERNATIONAL_TRADE": return "国际经济与贸易";
            // 通用
            case "ADMINISTRATION": return "行政管理";
            default: return null;
        }
    }
}