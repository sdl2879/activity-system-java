package com.campus.activity.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component; // 注：原代码中该注解仅导入但未使用

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

// 实现 Spring 的 Converter 接口，泛型：<源类型String, 目标类型LocalDateTime>
public class GlobalDateConverter implements Converter<String, LocalDateTime> {

    // 定义两种日期格式的格式化器，静态常量避免重复创建
    // 格式1：带空格的常规格式（前端最常用，如 2026-03-03 14:30:00）
    private static final DateTimeFormatter SPACE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    // 格式2：ISO标准格式（前端JSON传参时常见，如 2026-03-03T14:30:00）
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public LocalDateTime convert(String source) {
        // 1. 空值处理：如果传入的字符串为空/Null，直接返回Null
        if (source == null || source.isEmpty()) {
            return null;
        }

        // 2. 多格式依次尝试解析
        try {
            // 优先尝试解析空格格式（最常用）
            return LocalDateTime.parse(source, SPACE_FORMATTER);
        } catch (Exception e) { // 空格格式解析失败，捕获异常
            try {
                // 再尝试解析ISO格式（带T）
                return LocalDateTime.parse(source, ISO_FORMATTER);
            } catch (Exception ex) { // 两种格式都失败，抛出明确异常
                throw new IllegalArgumentException("日期格式不正确，应该使用 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd'T'HH:mm:ss 格式");
            }
        }
    }
}