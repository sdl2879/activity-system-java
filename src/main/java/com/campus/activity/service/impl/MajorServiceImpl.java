package com.campus.activity.service.lmpl;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.service.MajorService;
import org.springframework.stereotype.Service;
import com.campus.activity.entity.Major;
import com.campus.activity.mapper.MajorMapper;

@Service
public class MajorServiceImpl extends ServiceImpl<MajorMapper, Major> implements MajorService {
}