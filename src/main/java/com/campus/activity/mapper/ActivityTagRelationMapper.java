package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.ActivityTagRelation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动 - 标签关联 Mapper 接口
 */
@Mapper
public interface ActivityTagRelationMapper extends BaseMapper<ActivityTagRelation> {
    // 这里可以扩展自定义查询方法，如果需要复杂的联表统计
}