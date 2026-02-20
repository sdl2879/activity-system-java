package com.campus.activity.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.User;

import java.time.LocalDate;
import java.util.List;

/**
 * 用户服务接口
 * 权限说明：
 * - SUPER_ADMIN：所有操作权限
 * - COLLEGE_ADMIN：仅操作本院系用户
 * - ORGANIZER/STUDENT：仅查询自身信息（无列表/修改/删除权限）
 */
public interface UserService {

    // ==================== 常量定义（统一管理） ====================
    // 角色常量
    String ROLE_SUPER_ADMIN = "SUPER_ADMIN";
    String ROLE_COLLEGE_ADMIN = "COLLEGE_ADMIN";
    String ROLE_ORGANIZER = "ORGANIZER";
    String ROLE_STUDENT = "STUDENT";

    // 状态常量
    Integer STATUS_DISABLED = 0;
    Integer STATUS_NORMAL = 1;

    // 密码复杂度正则常量（8-20位，必须包含字母和数字）
    String PASSWORD_REGEX = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{8,20}$";

    // 分页参数常量
    int MIN_PAGE_NUM = 1;
    int MIN_PAGE_SIZE = 1;
    int MAX_PAGE_SIZE = 100;

    // 活动分范围常量
    int MIN_POINTS = 0;
    int MAX_POINTS = 100;

    /**
     * 分页查询用户列表（新增班级/创建时间筛选）
     * @param pageNum 页码（最小1）
     * @param pageSize 每页条数（1-100）
     * @param username 用户名（模糊查询）
     * @param role 角色（STUDENT/ORGANIZER/COLLEGE_ADMIN/SUPER_ADMIN）
     * @param status 状态（0禁用/1正常）
     * @param college 院系（编码/名称均可）
     * @param major 专业（编码/名称均可）
     * @param className 班级（适配实体类className）
     * @param minPoints 最低活动分（≥0）
     * @param maxPoints 最高活动分（≤100）
     * @param createTimeStart 创建时间起始
     * @param createTimeEnd 创建时间结束
     * @return 分页用户列表
     */
    Page<User> getUserList(int pageNum, int pageSize, String username, String role, Integer status,
                           String college, String major, String className, Integer minPoints, Integer maxPoints,
                           LocalDate createTimeStart, LocalDate createTimeEnd);

    /**
     * 根据ID查询用户
     * @param id 用户ID
     * @return 用户信息
     */
    User getUserById(Long id);

    /**
     * 创建用户
     * @param user 用户信息（用户名、密码为必填）
     */
    void createUser(User user);

    /**
     * 更新用户信息
     * @param user 用户信息（ID为必填）
     */
    void updateUser(User user);

    /**
     * 删除用户
     * @param id 用户ID（禁止删除超级管理员）
     */
    void deleteUser(Long id);

    /**
     * 批量删除用户（新增：适配前端批量操作）
     * @param ids 用户ID列表
     */
    void batchDeleteUser(List<Long> ids);

    /**
     * 更新用户状态
     * @param id 用户ID
     * @param status 状态（0禁用/1正常）
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 批量更新用户状态（新增：适配前端批量操作）
     * @param ids 用户ID列表
     * @param status 目标状态（0禁用/1正常）
     */
    void batchUpdateUserStatus(List<Long> ids, Integer status);

    /**
     * 重置用户密码
     * @param id 用户ID
     * @param newPassword 新密码（需符合复杂度要求：8-20位，包含字母+数字）
     */
    void resetPassword(Long id, String newPassword);

    /**
     * 更新用户兴趣标签
     * @param userId 用户ID
     * @param interestTags 兴趣标签（JSON数组格式）
     */
    void updateUserInterests(Long userId, String interestTags);

    /**
     * 导出用户列表（新增：适配前端导出功能）
     * @param username 用户名筛选
     * @param role 角色筛选
     * @param status 状态筛选
     * @param college 院系筛选
     * @param major 专业筛选
     * @param className 班级筛选
     * @param minPoints 最低活动分
     * @param maxPoints 最高活动分
     * @param createTimeStart 创建时间起始
     * @param createTimeEnd 创建时间结束
     * @return 符合条件的所有用户
     */
    List<User> exportUserList(String username, String role, Integer status,
                              String college, String major, String className,
                              Integer minPoints, Integer maxPoints,
                              LocalDate createTimeStart, LocalDate createTimeEnd);
}