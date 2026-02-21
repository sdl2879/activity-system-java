package com.campus.activity.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
@TableName("activity")
@JsonIgnoreProperties(ignoreUnknown = true)
public class Activity {

    // ================= 数据库映射字段 (Database Fields) =================

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 活动标题 */
    private String title;

    /** 活动详细描述，支持富文本 */
    private String description;

    /** 活动分类：学术/文体/志愿/社团/其他 */
    private String category;

    /** 活动标签集合，JSON格式存储，例如：["编程竞赛","创新创业讲座"] */
    private String tags;

    /** 活动举办地点 */
    private String location;

    /** 活动开始时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("start_time")
    private LocalDateTime startTime;

    /** 活动结束时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @TableField("end_time")
    private LocalDateTime endTime;
    /**
     * 标签ID列表（用于接收前端参数）
     */
    @TableField(exist = false)
    private List<Long> tagIds;

    /**
     * 关联的标签详情列表（返回给前端）
     */
    @TableField(exist = false)
    private List<ActivityTag> tagList;
    /** 活动分值，参与者可获得的活动积分 */
    private Integer score;

    /** 最大报名人数，0表示不限人数 */
    @TableField("max_participants")
    private Integer maxParticipants;

    /** 当前已报名人数 */
    @TableField("current_participants")
    private Integer currentParticipants;

    /** 活动封面图片URL */
    @TableField("cover_image")
    private String coverImage;

    /** 活动附件列表，JSON格式存储 */
    private String attachments;

    /** 组织者用户ID，关联user表 */
    @TableField("organizer_id")
    private Long organizerId;

    /** 组织者名称冗余字段，便于快速展示 */
    @TableField("organizer_name")
    private String organizerName;

    /** 【新增】活动范围类型：0-全校，1-学院，2-专业，3-班级 */
    @TableField("scope_type")
    private Integer scopeType;

    /** 活动生命周期状态：0-草稿，1-待审核，2-已发布，3-进行中，4-已结束，5-已取消 */
    private Integer status;

    /** 审核状态：0-待审核，1-通过，2-拒绝 */
    @TableField("audit_status")
    private Integer auditStatus;

    /** 审核拒绝原因或备注 */
    @TableField("audit_remark")
    private String auditRemark;

    /** 活动浏览量统计 */
    @TableField("view_count")
    private Integer viewCount;

    /** 活动点赞量统计 */
    @TableField("like_count")
    private Integer likeCount;

    /** 面向学院ID */
    @TableField("target_college_id")
    private Long targetCollegeId;

    /** 面向学院名称冗余 */
    @TableField("target_college_name")
    private String targetCollegeName;

    /** 面向专业ID */
    @TableField("target_major_id")
    private Long targetMajorId;

    /** 面向专业名称冗余 */
    @TableField("target_major_name")
    private String targetMajorName;

    /** 面向班级ID */
    @TableField("target_class_id")
    private Long targetClassId;

    /** 面向班级名称冗余 */
    @TableField("target_class_name")
    private String targetClassName;

    /** 活动创建时间 */
    @TableField(fill = FieldFill.INSERT)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime createTime;

    /** 活动信息最后更新时间 */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private LocalDateTime updateTime;

    // ================= 非数据库映射字段 (VO Fields) =================

    /** 所属学院名称（来自college表） */
    @TableField(exist = false)
    private String collegeName;

    /** 标签颜色（来自activity_tag表） */
    @TableField(exist = false)
    private String tagColor;

    /** 标签图标（来自activity_tag表） */
    @TableField(exist = false)
    private String tagIcon;

    /** 是否已满员（计算字段） */
    @TableField(exist = false)
    private Boolean isFull;

    /** 标签名称列表（来自activity_tag表） */
    @TableField(exist = false)
    private List<String> tagNameList;
    /** 活动时长（小时） */
    @TableField("duration")
    private Integer duration;

    /** 限制专业列表（预留） */
    @TableField(exist = false)
    private List<String> limitMajors;

    // ================= 辅助方法 =================

    /** 获取活动范围（兼容旧代码，现在直接用scopeType） */
    public Integer getScope() {
        return scopeType;
    }

    /** 获取学院ID（兼容旧代码） */
    public Long getCollegeId() {
        return targetCollegeId;
    }
}