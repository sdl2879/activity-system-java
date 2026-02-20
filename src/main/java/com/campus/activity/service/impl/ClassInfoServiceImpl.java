package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.entity.ClassInfo;
import com.campus.activity.mapper.ClassInfoMapper;
import com.campus.activity.service.ClassInfoService;
import org.springframework.stereotype.Service;

/**
 * 班级服务实现类
 */
@Service
public class ClassInfoServiceImpl extends ServiceImpl<ClassInfoMapper, ClassInfo> implements ClassInfoService {
}