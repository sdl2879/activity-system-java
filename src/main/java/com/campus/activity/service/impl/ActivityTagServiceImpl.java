package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.mapper.ActivityTagMapper;
import com.campus.activity.service.ActivityTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityTagServiceImpl extends ServiceImpl<ActivityTagMapper, ActivityTag> implements ActivityTagService {

    @Override
    public Page<ActivityTag> getTagList(int pageNum, int pageSize, String category, String keyword) {
        Page<ActivityTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();

        // 分类筛选
        if (category != null && !category.trim().isEmpty()) {
            wrapper.eq(ActivityTag::getCategory, category);
        }

        // 【修复】关键词筛选：将 getTagName() 改为 getName()
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(ActivityTag::getName, keyword);
        }

        // 只查启用的标签 (status = 1)
        wrapper.eq(ActivityTag::getStatus, 1);

        // 排序
        wrapper.orderByDesc(ActivityTag::getSortOrder, ActivityTag::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public List<ActivityTag> getAllTags() {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public List<ActivityTag> getTagsByCategory(String category) {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getCategory, category)
                .eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public void createTag(ActivityTag tag) {
        // 这里可以添加名称唯一性校验逻辑
        this.save(tag);
    }

    @Override
    public void updateTag(ActivityTag tag) {
        this.updateById(tag);
    }

    @Override
    public void deleteTag(Long id) {
        this.removeById(id);
    }

    @Override
    public void incrementUsageCount(Long id) {
        this.lambdaUpdate()
                .eq(ActivityTag::getId, id)
                .setSql("usage_count = usage_count + 1")
                .update();
    }
}