package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.service.CollegeService;
import org.springframework.stereotype.Service;
import com.campus.activity.entity.College;
import com.campus.activity.mapper.CollegeMapper;

@Service
public class CollegeServiceImpl extends ServiceImpl<CollegeMapper, College> implements CollegeService {
}