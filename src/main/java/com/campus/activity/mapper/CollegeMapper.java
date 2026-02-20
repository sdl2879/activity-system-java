package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import com.campus.activity.entity.College;

@Mapper
public interface CollegeMapper extends BaseMapper<College> {
}