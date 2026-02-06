package com.campus.activity.vo;

import com.campus.activity.entity.Activity;
import lombok.Data;
import java.util.List;

@Data
public class AiChatResponse {
    /**
     * AI 回复文本
     */
    private String reply;

    /**
     * 推荐的活动列表
     */
    private List<Activity> activities;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 错误信息
     */
    private String errorMessage;
}