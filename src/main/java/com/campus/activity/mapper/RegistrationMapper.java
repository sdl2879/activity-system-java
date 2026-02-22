package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.dto.RegistrationWithActivityDTO;
import com.campus.activity.entity.Registration;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.ResultType; // <--- 必须导入这个

import java.util.List;
import java.util.Map;

@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {

    /**
     * 批量统计每个活动的有效报名人数
     * 返回 Map<Key=activityId, Value=count>
     *
     * 【修复点】：
     * 1. 添加 @ResultType(Map.class) 告诉 MyBatis 返回的是 Map 集合，而不是单个对象。
     * 2. SQL 中确保第一列是 Key (activity_id)，第二列是 Value (count)。
     */
    @Select("<script>" +
            "SELECT activity_id, COUNT(*) AS value " +
            "FROM registration " +
            "WHERE activity_id IN " +
            "<foreach item='id' collection='activityIds' open='(' separator=',' close=')'>" +
            "#{id}" +
            "</foreach>" +
            " AND status != -1 " +
            "GROUP BY activity_id" +
            "</script>")
    @ResultType(Map.class) // <--- 核心修复：显式指定返回类型为 Map
    Map<Long, Integer> countGroupByActivityIds(@Param("activityIds") List<Long> activityIds);

    /**
     * 单条统计有效报名人数
     */
    @Select("SELECT COUNT(*) FROM registration WHERE activity_id = #{activityId} AND status != -1")
    Integer countValidRegistrations(@Param("activityId") Long activityId);

    /**
     * 查询用户报名记录及关联活动详情
     */
    @Select("<script>" +
            "SELECT " +
            "r.id AS id, " +
            "r.user_id AS userId, " +
            "r.activity_id AS activityId, " +
            "r.status AS status, " +
            "r.create_time AS createTime, " +
            "a.id AS activity_id, " +
            "a.title AS activity_title, " +
            "a.description AS activity_description, " +
            "a.start_time AS activity_startTime, " +
            "a.end_time AS activity_endTime, " +
            "a.location AS activity_location, " +
            "a.max_participants AS activity_maxParticipants " +
            "FROM registration r " +
            "LEFT JOIN activity a ON r.activity_id = a.id " +
            "WHERE r.user_id = #{userId} AND r.status != -1 " +
            "ORDER BY r.create_time DESC" +
            "</script>")
    List<RegistrationWithActivityDTO> selectWithActivityByUserId(@Param("userId") Long userId);
}