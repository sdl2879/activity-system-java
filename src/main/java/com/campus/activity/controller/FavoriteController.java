package com.campus.activity.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.campus.activity.common.Result;
import com.campus.activity.entity.Activity;
import com.campus.activity.entity.Favorite;
import com.campus.activity.mapper.ActivityMapper;
import com.campus.activity.mapper.FavoriteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/favorites")
@RequiredArgsConstructor
public class FavoriteController {
    
    private final FavoriteMapper favoriteMapper;
    private final ActivityMapper activityMapper;
    
    @GetMapping("/user/{userId}")
    public Result<List<Activity>> getUserFavorites(@PathVariable Long userId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.orderByDesc(Favorite::getCreateTime);
        
        List<Favorite> favorites = favoriteMapper.selectList(wrapper);
        List<Activity> activities = favorites.stream()
                .map(f -> activityMapper.selectById(f.getActivityId()))
                .filter(a -> a != null)
                .collect(Collectors.toList());
        
        return Result.success(activities);
    }
    
    @PostMapping
    public Result<Void> addFavorite(@RequestBody Favorite favorite) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, favorite.getUserId());
        wrapper.eq(Favorite::getActivityId, favorite.getActivityId());
        
        if (favoriteMapper.selectCount(wrapper) > 0) {
            return Result.success();
        }
        
        favorite.setCreateTime(new Date());
        favoriteMapper.insert(favorite);
        return Result.success();
    }
    
    @DeleteMapping("/user/{userId}/activity/{activityId}")
    public Result<Void> removeFavorite(@PathVariable Long userId, @PathVariable Long activityId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getActivityId, activityId);
        favoriteMapper.delete(wrapper);
        return Result.success();
    }
    
    @GetMapping("/check")
    public Result<Boolean> checkFavorite(@RequestParam Long userId, @RequestParam Long activityId) {
        LambdaQueryWrapper<Favorite> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Favorite::getUserId, userId);
        wrapper.eq(Favorite::getActivityId, activityId);
        boolean exists = favoriteMapper.selectCount(wrapper) > 0;
        return Result.success(exists);
    }
}
