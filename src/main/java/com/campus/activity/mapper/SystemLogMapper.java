package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.SystemLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 系统日志 Mapper 接口
 * 继承 BaseMapper，自动获得基础 CRUD 能力。
 * 若需复杂统计 SQL，可在此扩展方法。
 */
@Mapper
public interface SystemLogMapper extends BaseMapper<SystemLog> {
    // 当前使用 MyBatis-Plus 默认实现，无需额外 XML 配置
}