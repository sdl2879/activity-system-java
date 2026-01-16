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

@RestController
@RequestMapping("/api/comments")
@RequiredArgsConstructor
public class CommentController {
    
    private final CommentMapper commentMapper;
    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;
    
    @GetMapping
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<PageResult<Comment>> getCommentList(
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize,
            @RequestParam(required = false) String activityTitle,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) Integer rating) {
        
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        
        if (activityTitle != null && !activityTitle.isEmpty()) {
            wrapper.like(Comment::getActivityTitle, activityTitle);
        }
        if (username != null && !username.isEmpty()) {
            wrapper.like(Comment::getUsername, username);
        }
        if (rating != null) {
            wrapper.eq(Comment::getRating, rating);
        }
        
        wrapper.orderByDesc(Comment::getCreateTime);
        
        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }
    
    @GetMapping("/{id}")
    public Result<Comment> getCommentById(@PathVariable Long id) {
        return Result.success(commentMapper.selectById(id));
    }
    
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('COLLEGE_ADMIN','SUPER_ADMIN')")
    public Result<Void> deleteComment(@PathVariable Long id) {
        commentMapper.deleteById(id);
        return Result.success();
    }
    
    @GetMapping("/activities/{activityId}")
    public Result<PageResult<Comment>> getActivityComments(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize) {
        
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comment::getActivityId, activityId);
        wrapper.orderByDesc(Comment::getCreateTime);
        
        Page<Comment> page = commentMapper.selectPage(new Page<>(pageNum, pageSize), wrapper);
        return Result.success(PageResult.of(page));
    }
    
    @PostMapping
    public Result<Comment> createComment(@RequestBody Comment comment) {
        comment.setCreateTime(java.time.LocalDateTime.now());
        commentMapper.insert(comment);
        return Result.success(comment);
    }
}
