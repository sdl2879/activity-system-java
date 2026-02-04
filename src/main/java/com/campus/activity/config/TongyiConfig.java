package com.campus.activity.config;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Data
@Component
public class TongyiConfig {

    /**
     * 阿里云 API Key
     */
    @Value("${tongyi.api-key:}")
    private String apiKey;

    /**
     * 模型名称，默认 qwen-turbo
     */
    @Value("${tongyi.model:qwen-turbo}")
    private String model = "qwen-turbo";

    /**
     * API 地址 - ✅ 新版兼容接口（支持 messages 格式）
     */
    @Value("${tongyi.api-url:https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions}")
    private String apiUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions";
}