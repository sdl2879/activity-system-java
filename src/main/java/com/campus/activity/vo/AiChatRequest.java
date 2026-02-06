package com.campus.activity.vo;

import lombok.Data;
import java.util.List;

@Data
public class AiChatRequest {
    /**
     * 用户消息
     */
    private String message;

    /**
     * 历史对话记录（可选）
     */
    private List<ChatMessage> history;

    @Data
    public static class ChatMessage {
        private String role;  // user / assistant
        private String content;
    }
}