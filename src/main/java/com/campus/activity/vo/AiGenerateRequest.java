package com.campus.activity.vo;

import lombok.Data;

@Data
public class AiGenerateRequest {

    /**
     * 用户输入的提示词
     */
    private String prompt;

    /**
     * 期望的活动类型：学术/文体/志愿/社团
     */
    private String preferredCategory;

    /**
     * 目标院系（可选）
     */
    private String targetDept;

    /**
     * 是否基于历史活动生成
     */
    private Boolean basedOnHistory = false;
}