package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.mapper.ActivityTagMapper;
import com.campus.activity.service.ActivityTagService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

// 活动标签业务服务实现类
@Service
@RequiredArgsConstructor
public class ActivityTagServiceImpl implements ActivityTagService {

    // 注入标签Mapper
    private final ActivityTagMapper activityTagMapper;

    @Override
    public Page<ActivityTag> getTagList(int pageNum, int pageSize, String category, String keyword) {
        Page<ActivityTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();

        // 按分类筛选
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ActivityTag::getCategory, category);
        }

        // 关键词模糊查名称/描述
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(ActivityTag::getName, keyword)
                    .or()
                    .like(ActivityTag::getDescription, keyword);
        }

        // 仅查启用标签，按使用次数降序、排序号升序
        wrapper.eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getUsageCount)
                .orderByAsc(ActivityTag::getSortOrder);

        return activityTagMapper.selectPage(page, wrapper);
    }

    @Override
    public List<ActivityTag> getAllTags() {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getUsageCount)
                .orderByAsc(ActivityTag::getSortOrder);
        return activityTagMapper.selectList(wrapper);
    }

    @Override
    public List<ActivityTag> getTagsByCategory(String category) {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getCategory, category)
                .eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getUsageCount);
        return activityTagMapper.selectList(wrapper);
    }

    @Override
    public void createTag(ActivityTag tag) {
        // 检查标签名是否已存在
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getName, tag.getName());
        if (activityTagMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("标签名称已存在");
        }

        activityTagMapper.insert(tag);
    }

    @Override
    public void updateTag(ActivityTag tag) {
        activityTagMapper.updateById(tag);
    }

    @Override
    public void deleteTag(Long id) {
        activityTagMapper.deleteById(id);
    }

    @Override
    public void incrementUsageCount(Long id) {
        ActivityTag tag = activityTagMapper.selectById(id);
        if (tag != null) {
            tag.setUsageCount(tag.getUsageCount() + 1); // 使用次数自增
            activityTagMapper.updateById(tag);
        }
    }
}