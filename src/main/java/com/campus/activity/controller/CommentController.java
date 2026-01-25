package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.common.Result;
import com.campus.activity.common.PageResult;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Comment;
import com.campus.activity.entity.User;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.CommentMapper;
import com.campus.activity.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

/**
 * 评论模块控制器
 * 处理评论的增删查、分页查询、按活动ID查询等核心逻辑
 */
@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {

    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;

    /**
     * 管理员分页查询评论（支持按活动标题/用户名/评分筛选）
     * @param pageNum 页码
     * @param pageSize 页大小
     * @param activityTitle 活动标题（模糊匹配）
     * @param username 用户名（模糊匹配）
     * @param rating 评分（精确匹配，1-5星）
     * @return 分页评论列表
     */
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')") // 仅学院/超级管理员可访问
    public Result<PageResult<Comment>> getCommentList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String activityTitle,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer rating) {

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        // 动态拼接筛选条件
        if (activityTitle != null && !activityTitle.isEmpty()) {
            wrapper.like(Comment::getActivityTitle, activityTitle);
        }
        if (username != null && !username.isEmpty()) {
            wrapper.like(Comment::getUsername, username);
        }
        if (rating != null) {
            wrapper.eq(Comment::getRating, rating);
        }
        // 按创建时间降序排列
        wrapper.orderByDesc(Comment::getCreateTime);

        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }

    /**
     * 根据ID查询单条评论
     * @param id 评论ID
     * @return 评论详情
     */
    @GetMapping("/{id}")
    public Result<Comment> getCommentById(@PathVariable Long id) {
        return Result.success(commentMapper.selectById(id));
    }

    /**
     * 管理员删除评论
     * @param id 评论ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')") // 仅学院/超级管理员可删除
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 按活动ID分页查询评论
     * @param activityId 活动ID
     * @param pageNum 页码
     * @param pageSize 页大小
     * @return 该活动下的分页评论列表
     */
    @GetMapping("/activities/{activityId}")
    public Result<PageResult<Comment>> getActivityComments(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {

        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getActivityId, activityId); // 匹配活动ID
        wrapper.orderByDesc(Comment::getCreateTime); // 按创建时间降序

        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }

    /**
     * 新增评论（自动填充创建时间）
     * @param comment 评论实体（含活动ID/用户ID/内容/评分等）
     * @return 新增后的评论（含自增ID）
     */
    @PostMapping
    public Result<Comment> createComment(@RequestBody Comment comment) {
        comment.setCreateTime(java.time.LocalDateTime.now());
        commentMapper.insert(comment);
        return Result.success(comment);
    }
}