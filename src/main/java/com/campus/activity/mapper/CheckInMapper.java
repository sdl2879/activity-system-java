package com.campus.activity.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.campus.activity.entity.CheckIn;
import org.apache.ibatis.annotations.Mapper;

/**
 * 签到数据访问接口
 *
 * 继承 MyBatis-Plus BaseMapper，自动提供 CRUD 方法
 */
@Mapper
public interface CheckInMapper extends BaseMapper<CheckIn> {
}