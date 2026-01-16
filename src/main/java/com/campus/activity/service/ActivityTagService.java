package com.campus.activity.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.mapper.ActivityTagMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityTagService {
    
    private final ActivityTagMapper activityTagMapper;
    
    public Page<ActivityTag> getTagList(int pageNum, int pageSize, String category, String keyword) {
        Page<ActivityTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        
        if (category != null && !category.isEmpty()) {
            wrapper.eq(ActivityTag::getCategory, category);
        }
        
        if (keyword != null && !keyword.isEmpty()) {
            wrapper.like(ActivityTag::getName, keyword)
                   .or()
                   .like(ActivityTag::getDescription, keyword);
        }
        
        wrapper.eq(ActivityTag::getStatus, 1)
               .orderByDesc(ActivityTag::getUsageCount)
               .orderByAsc(ActivityTag::getSortOrder);
        
        return activityTagMapper.selectPage(page, wrapper);
    }
    
    public List<ActivityTag> getAllTags() {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getStatus, 1)
               .orderByDesc(ActivityTag::getUsageCount)
               .orderByAsc(ActivityTag::getSortOrder);
        return activityTagMapper.selectList(wrapper);
    }
    
    public List<ActivityTag> getTagsByCategory(String category) {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getCategory, category)
               .eq(ActivityTag::getStatus, 1)
               .orderByDesc(ActivityTag::getUsageCount);
        return activityTagMapper.selectList(wrapper);
    }
    
    public void createTag(ActivityTag tag) {
        // 检查标签名是否已存在
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getName, tag.getName());
        if (activityTagMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("标签名称已存在");
        }
        
        activityTagMapper.insert(tag);
    }
    
    public void updateTag(ActivityTag tag) {
        activityTagMapper.updateById(tag);
    }
    
    public void deleteTag(Long id) {
        activityTagMapper.deleteById(id);
    }
    
    public void incrementUsageCount(Long id) {
        ActivityTag tag = activityTagMapper.selectById(id);
        if (tag != null) {
            tag.setUsageCount(tag.getUsageCount() + 1);
            activityTagMapper.updateById(tag);
        }
    }
}
