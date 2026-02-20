package com.campus.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.campus.activity.entity.ActivityTag;
import com.campus.activity.mapper.ActivityTagMapper;
import com.campus.activity.service.ActivityTagService;
import com.campus.activity.vo.TagTreeVO;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ActivityTagServiceImpl extends ServiceImpl<ActivityTagMapper, ActivityTag> implements ActivityTagService {

    // ==================== 分类管理 ====================

    @Override
    public List<TagTreeVO> getTagTree() {
        // 1. 查询所有分类（一级）
        LambdaQueryWrapper<ActivityTag> catWrapper = new LambdaQueryWrapper<>();
        catWrapper.eq(ActivityTag::getTagType, ActivityTag.TYPE_CATEGORY)
                .eq(ActivityTag::getStatus, 1)
                .orderByAsc(ActivityTag::getSortOrder);
        List<ActivityTag> categories = this.list(catWrapper);

        // 2. 查询所有标签（二级）
        LambdaQueryWrapper<ActivityTag> tagWrapper = new LambdaQueryWrapper<>();
        tagWrapper.eq(ActivityTag::getTagType, ActivityTag.TYPE_TAG)
                .eq(ActivityTag::getStatus, 1)
                .orderByAsc(ActivityTag::getSortOrder);
        List<ActivityTag> tags = this.list(tagWrapper);

        // 3. 🔥 修复：按 category 字段分组标签（而不是 parent_id）
        var tagMap = tags.stream().collect(Collectors.groupingBy(ActivityTag::getCategory));

        // 4. 组装树形结构
        List<TagTreeVO> result = new ArrayList<>();
        for (ActivityTag cat : categories) {
            TagTreeVO vo = new TagTreeVO();
            vo.setCategoryId(cat.getId());
            vo.setCategoryName(cat.getName());
            vo.setCategoryColor(cat.getColor());
            vo.setCategoryIcon(cat.getIcon());

            // 🔥 修复：用 category 名称匹配（学术、文体等）
            List<ActivityTag> childTags = tagMap.getOrDefault(cat.getName(), new ArrayList<>());
            List<TagTreeVO.TagItemVO> tagItems = childTags.stream().map(tag -> {
                TagTreeVO.TagItemVO item = new TagTreeVO.TagItemVO();
                item.setId(tag.getId());
                item.setName(tag.getName());
                item.setColor(tag.getColor());
                item.setIcon(tag.getIcon());
                return item;
            }).collect(Collectors.toList());

            vo.setTags(tagItems);
            result.add(vo);
        }

        return result;
    }

    @Override
    public List<ActivityTag> getCategories() {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getTagType, ActivityTag.TYPE_CATEGORY)
                .eq(ActivityTag::getStatus, 1)
                .orderByAsc(ActivityTag::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public void createCategory(ActivityTag category) {
        // 设置分类属性
        category.setTagType(ActivityTag.TYPE_CATEGORY);
        category.setLevel(ActivityTag.LEVEL_FIRST);
        category.setParentId(null);
        category.setStatus(1);
        category.setUsageCount(0);

        // 检查名称唯一性
        if (existsByName(category.getName())) {
            throw new RuntimeException("分类名称已存在");
        }

        this.save(category);
    }

    // ==================== 标签管理 ====================

    @Override
    public Page<ActivityTag> getTagList(int pageNum, int pageSize, Long categoryId, String keyword) {
        Page<ActivityTag> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();

        // 默认只查标签（不查分类）
        wrapper.eq(ActivityTag::getTagType, ActivityTag.TYPE_TAG);

        // 🔥 修复：按分类ID查询时，先获取分类名称，再用 category 字段筛选
        if (categoryId != null) {
            ActivityTag category = this.getById(categoryId);
            if (category != null) {
                wrapper.eq(ActivityTag::getCategory, category.getName());
            }
        }

        // 关键词筛选
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(ActivityTag::getName, keyword);
        }

        wrapper.eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getSortOrder, ActivityTag::getCreateTime);

        return this.page(page, wrapper);
    }

    @Override
    public List<ActivityTag> getTagsByCategoryId(Long categoryId) {
        // 🔥 修复：先获取分类名称，再用 category 字段查询
        ActivityTag category = this.getById(categoryId);
        if (category == null) {
            return new ArrayList<>();
        }

        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getCategory, category.getName())
                .eq(ActivityTag::getTagType, ActivityTag.TYPE_TAG)
                .eq(ActivityTag::getStatus, 1)
                .orderByDesc(ActivityTag::getSortOrder);
        return this.list(wrapper);
    }

    @Override
    public void createTag(ActivityTag tag) {
        // 必须指定分类
        if (tag.getParentId() == null) {
            throw new RuntimeException("必须指定所属分类");
        }

        // 校验分类是否存在
        ActivityTag category = this.getById(tag.getParentId());
        if (category == null || !category.isCategory()) {
            throw new RuntimeException("指定的分类不存在");
        }

        // 设置标签属性
        tag.setTagType(ActivityTag.TYPE_TAG);
        tag.setLevel(ActivityTag.LEVEL_SECOND);
        tag.setCategory(category.getName()); // 冗余存储分类名
        tag.setStatus(1);
        tag.setUsageCount(0);

        // 检查名称唯一性
        if (existsByName(tag.getName())) {
            throw new RuntimeException("标签名称已存在");
        }

        this.save(tag);
    }

    @Override
    public void updateTag(ActivityTag tag) {
        // 不允许修改类型和层级
        ActivityTag exist = this.getById(tag.getId());
        if (exist == null) {
            throw new RuntimeException("标签不存在");
        }

        // 保持原有类型和层级
        tag.setTagType(null);
        tag.setLevel(null);
        tag.setParentId(null); // 不允许修改所属分类

        this.updateById(tag);
    }

    @Override
    public void deleteTag(Long id) {
        ActivityTag tag = this.getById(id);
        if (tag == null) {
            return;
        }

        // 如果是分类，检查下是否有标签
        if (tag.isCategory()) {
            LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(ActivityTag::getCategory, tag.getName());
            long count = this.count(wrapper);
            if (count > 0) {
                throw new RuntimeException("该分类下存在标签，不能删除");
            }
        }

        this.removeById(id);
    }

    @Override
    public void incrementUsageCount(Long id) {
        this.lambdaUpdate()
                .eq(ActivityTag::getId, id)
                .setSql("usage_count = usage_count + 1")
                .update();
    }

    // ==================== 私有方法 ====================

    private boolean existsByName(String name) {
        LambdaQueryWrapper<ActivityTag> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ActivityTag::getName, name);
        return this.count(wrapper) > 0;
    }
}