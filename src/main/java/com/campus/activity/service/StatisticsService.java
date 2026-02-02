package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import java.util.List;
import java.util.Map;

/**
 * 活动统计服务接口
 * 定义所有活动统计相关的业务方法
 * @author 开发者
 * @date 2026-03-03
 */
public interface StatisticsService {

    /**
     * 获取活动概览统计数据
     * 包含：总活动数、已发布活动数、总报名数
     * @return 概览统计结果Map
     */
    Map<String, Object> getOverviewStatistics();

    /**
     * 获取按活动分类统计的数据
     * 统计每个分类下的活动数量
     * @return 分类统计列表
     */
    List<CategoryStatistics> getCategoryStatistics();

    /**
     * 获取热门活动列表
     * 按浏览量降序排列，返回指定数量的已发布活动
     * @param limit 返回的活动数量
     * @return 热门活动列表
     */
    List<Activity> getHotActivities(int limit);

    /**
     * 获取指定天数内的活动创建趋势
     * 按日期统计每天创建的活动数量
     * @param days 统计的天数
     * @return 活动趋势列表（日期+数量）
     */
    List<ActivityTrend> getActivityTrend(int days);

    /**
     * 获取分类详情统计数据
     * 包含每个分类的活动数、总浏览量、总点赞数、总参与人数
     * @return 分类详情统计列表
     */
    List<CategoryDetailStatistics> getCategoryDetailStatistics();

    /**
     * 获取活动散点图数据
     * 用于可视化展示活动的浏览、参与、点赞数据分布
     * @return 活动散点图数据列表
     */
    List<ActivityScatter> getActivityScatterData();

    /**
     * 获取按活动状态统计的数据
     * 统计每个状态下的活动数量，并映射状态名称
     * @return 状态统计列表
     */
    List<StatusStatistics> getStatusStatistics();

    // ========== 内部数据传输对象（DTO）定义 ==========

    /**
     * 分类统计DTO
     */
    class CategoryStatistics {
        private String category; // 活动分类
        private Integer count;   // 该分类下的活动数量

        // Getter & Setter
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }

    /**
     * 活动趋势DTO
     */
    class ActivityTrend {
        private String date;   // 日期（格式：MM-dd）
        private Integer count; // 当日创建的活动数量

        // Getter & Setter
        public String getDate() { return date; }
        public void setDate(String date) { this.date = date; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }

    /**
     * 分类详情统计DTO
     */
    class CategoryDetailStatistics {
        private String category;          // 活动分类
        private Integer count;            // 该分类下的活动数量
        private Integer viewCount;        // 该分类下的总浏览量
        private Integer likeCount;        // 该分类下的总点赞数
        private Integer participantCount; // 该分类下的总参与人数

        // Getter & Setter
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
        public Integer getViewCount() { return viewCount; }
        public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
        public Integer getLikeCount() { return likeCount; }
        public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
        public Integer getParticipantCount() { return participantCount; }
        public void setParticipantCount(Integer participantCount) { this.participantCount = participantCount; }
    }

    /**
     * 活动散点图DTO
     */
    class ActivityScatter {
        private String title;           // 活动标题
        private Integer viewCount;      // 浏览量
        private Integer participantCount; // 参与人数
        private Integer likeCount;      // 点赞数
        private String category;        // 活动分类

        // Getter & Setter
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public Integer getViewCount() { return viewCount; }
        public void setViewCount(Integer viewCount) { this.viewCount = viewCount; }
        public Integer getParticipantCount() { return participantCount; }
        public void setParticipantCount(Integer participantCount) { this.participantCount = participantCount; }
        public Integer getLikeCount() { return likeCount; }
        public void setLikeCount(Integer likeCount) { this.likeCount = likeCount; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
    }

    /**
     * 状态统计DTO
     */
    class StatusStatistics {
        private Integer status;      // 活动状态码
        private String statusName;   // 状态名称（如：草稿、已发布）
        private Integer count;       // 该状态下的活动数量

        // Getter & Setter
        public Integer getStatus() { return status; }
        public void setStatus(Integer status) { this.status = status; }
        public String getStatusName() { return statusName; }
        public void setStatusName(String statusName) { this.statusName = statusName; }
        public Integer getCount() { return count; }
        public void setCount(Integer count) { this.count = count; }
    }
}