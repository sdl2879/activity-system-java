package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.Activity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 活动 Mapper 接口
 * 继承 BaseMapper 后，无需编写任何 XML 或 @Select 注解即可实现 CRUD 和分页查询。
 * 复杂的动态查询逻辑已由 ActivityServiceImpl 中的 LambdaQueryWrapper 处理。
 */
@Mapper
public interface ActivityMapper extends BaseMapper<Activity> {
    // 不需要自定义方法
    // 之前的 selectActivityDetailPage 方法已移除，因为 Service 层未调用它，
    // 且其内部硬编码的字段名 (如 college_id) 容易导致 Unknown Column 错误。

    // ==================== AI智能推荐SQL（新增）====================

    /**
     * 统计用户已完成的活动数（registration表status=1）
     */
    @Select("SELECT COUNT(*) FROM registration WHERE user_id = #{userId} AND status = 1")
    int countUserCompletedRegistrations(@Param("userId") Long userId);

    /**
     * 获取用户参与过的活动分类列表
     */
    @Select("SELECT DISTINCT a.category FROM activity a " +
            "INNER JOIN registration r ON a.id = r.activity_id " +
            "WHERE r.user_id = #{userId} AND r.status = 1 " +
            "AND a.category IN ('学术', '文体', '志愿', '社团', '竞赛', '讲座')")
    List<String> selectUserParticipatedCategories(@Param("userId") Long userId);

    /**
     * 从user_behavior表获取用户搜索/浏览的分类偏好（最近N天）
     */
    @Select("SELECT DISTINCT behavior_data FROM user_behavior " +
            "WHERE user_id = #{userId} " +
            "AND behavior_type IN ('view', 'click', 'search') " +
            "AND create_time > DATE_SUB(NOW(), INTERVAL #{days} DAY) " +
            "AND behavior_data IS NOT NULL")
    List<String> selectUserBehaviorCategories(@Param("userId") Long userId, @Param("days") int days);

    /**
     * 获取用户已参与的活动ID列表
     */
    @Select("SELECT activity_id FROM registration WHERE user_id = #{userId} AND status = 1 " +
            "UNION " +
            "SELECT activity_id FROM check_in WHERE user_id = #{userId}")
    List<Long> selectUserParticipatedActivityIds(@Param("userId") Long userId);
}