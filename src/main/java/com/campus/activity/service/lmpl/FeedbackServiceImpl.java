package com.campus.activity.service.lmpl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.campus.activity.entity.Feedback;
import com.campus.activity.mapper.FeedbackMapper;
import com.campus.activity.service.FeedbackService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class FeedbackServiceImpl implements FeedbackService {

    private final FeedbackMapper feedbackMapper;

    @Override
    public void submitFeedback(Feedback feedback) {
        // 检查是否已提交反馈
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getActivityId, feedback.getActivityId())
                .eq(Feedback::getUserId, feedback.getUserId());

        if (feedbackMapper.selectCount(wrapper) > 0) {
            throw new RuntimeException("已提交反馈，请勿重复提交");
        }

        feedbackMapper.insert(feedback);
    }

    @Override
    public Page<Feedback> getAllFeedbackList(int pageNum, int pageSize, Long activityId) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        if (activityId != null) {
            wrapper.eq(Feedback::getActivityId, activityId);
        }
        wrapper.orderByDesc(Feedback::getCreateTime);
        return feedbackMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<Feedback> getFeedbackList(Long activityId, int pageNum, int pageSize) {
        Page<Feedback> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getActivityId, activityId)
                .orderByDesc(Feedback::getCreateTime);
        return feedbackMapper.selectPage(page, wrapper);
    }

    @Override
    public Map<String, Object> getFeedbackStatistics(Long activityId) {
        LambdaQueryWrapper<Feedback> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Feedback::getActivityId, activityId);
        List<Feedback> feedbacks = feedbackMapper.selectList(wrapper);

        Map<String, Object> stats = new HashMap<>();
        if (feedbacks.isEmpty()) {
            stats.put("count", 0);
            stats.put("avgOverallRating", 0.0);
            stats.put("avgContentRating", 0.0);
            stats.put("avgOrganizationRating", 0.0);
            stats.put("avgVenueRating", 0.0);
            stats.put("recommendRate", 0.0);
            return stats;
        }

        double avgOverall = feedbacks.stream()
                .mapToInt(Feedback::getOverallRating)
                .average().orElse(0.0);

        double avgContent = feedbacks.stream()
                .filter(f -> f.getContentRating() != null)
                .mapToInt(Feedback::getContentRating)
                .average().orElse(0.0);

        double avgOrganization = feedbacks.stream()
                .filter(f -> f.getOrganizationRating() != null)
                .mapToInt(Feedback::getOrganizationRating)
                .average().orElse(0.0);

        double avgVenue = feedbacks.stream()
                .filter(f -> f.getVenueRating() != null)
                .mapToInt(Feedback::getVenueRating)
                .average().orElse(0.0);

        long recommendCount = feedbacks.stream()
                .filter(f -> f.getWouldRecommend() != null && f.getWouldRecommend())
                .count();

        double recommendRate = (double) recommendCount / feedbacks.size() * 100;

        stats.put("count", feedbacks.size());
        stats.put("avgOverallRating", Math.round(avgOverall * 10) / 10.0);
        stats.put("avgContentRating", Math.round(avgContent * 10) / 10.0);
        stats.put("avgOrganizationRating", Math.round(avgOrganization * 10) / 10.0);
        stats.put("avgVenueRating", Math.round(avgVenue * 10) / 10.0);
        stats.put("recommendRate", Math.round(recommendRate * 10) / 10.0);

        return stats;
    }
}