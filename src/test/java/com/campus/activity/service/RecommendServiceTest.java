package com.campus.activity.service;

import com.campus.activity.entity.Activity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * 推荐算法测试类
 */
@SpringBootTest
public class RecommendServiceTest {
    
    @Autowired
    private RecommendService recommendService;
    
    /**
     * 测试基本推荐功能
     */
    @Test
    public void testGetRecommendedActivities() {
        Long userId = 5L; // test_user_1 (AI爱好者)
        int limit = 10;
        
        List<Activity> recommendations = recommendService.getRecommendedActivities(userId, limit);
        
        assertNotNull(recommendations);
        assertTrue(recommendations.size() <= limit);
        
        // 打印推荐结果
        System.out.println("=== 用户 " + userId + " 的推荐活动 ===");
        for (int i = 0; i < recommendations.size(); i++) {
            Activity activity = recommendations.get(i);
            System.out.println((i + 1) + ". " + activity.getTitle() + 
                             " [" + activity.getCategory() + "]" +
                             " - 浏览:" + activity.getViewCount() +
                             " 报名:" + activity.getCurrentParticipants() + "/" + activity.getMaxParticipants());
        }
    }
    
    /**
     * 测试不同用户的推荐差异性
     */
    @Test
    public void testRecommendationDiversity() {
        Long user1 = 5L; // AI爱好者
        Long user2 = 6L; // 艺术爱好者
        
        List<Activity> rec1 = recommendService.getRecommendedActivities(user1, 5);
        List<Activity> rec2 = recommendService.getRecommendedActivities(user2, 5);
        
        System.out.println("=== AI爱好者的推荐 ===");
        rec1.forEach(a -> System.out.println(a.getTitle() + " [" + a.getCategory() + "]"));
        
        System.out.println("\n=== 艺术爱好者的推荐 ===");
        rec2.forEach(a -> System.out.println(a.getTitle() + " [" + a.getCategory() + "]"));
        
        assertFalse(rec1.isEmpty());
        assertFalse(rec2.isEmpty());
    }
    
    /**
     * 测试缓存功能
     */
    @Test
    public void testRecommendationCache() {
        Long userId = 5L;
        
        long start1 = System.currentTimeMillis();
        List<Activity> rec1 = recommendService.getRecommendedActivities(userId, 10);
        long time1 = System.currentTimeMillis() - start1;
        
        long start2 = System.currentTimeMillis();
        List<Activity> rec2 = recommendService.getRecommendedActivities(userId, 10);
        long time2 = System.currentTimeMillis() - start2;
        
        System.out.println("首次查询耗时: " + time1 + "ms");
        System.out.println("缓存查询耗时: " + time2 + "ms");
        
        assertNotNull(rec1);
        assertNotNull(rec2);
        assertEquals(rec1.size(), rec2.size());
    }
    
    /**
     * 测试清除缓存
     */
    @Test
    public void testClearCache() {
        Long userId = 5L;
        
        // 生成推荐并缓存
        recommendService.getRecommendedActivities(userId, 10);
        
        // 清除缓存
        recommendService.clearUserRecommendCache(userId);
        
        // 再次查询（应该重新计算）
        List<Activity> recommendations = recommendService.getRecommendedActivities(userId, 10);
        
        assertNotNull(recommendations);
        System.out.println("缓存已清除，重新生成推荐");
    }
}
