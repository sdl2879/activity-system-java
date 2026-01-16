package com.campus.activity.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class GlobalDateConverter implements Converter<String, LocalDateTime> {

    private static final DateTimeFormatter SPACE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
    private static final DateTimeFormatter ISO_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss");

    @Override
    public LocalDateTime convert(String source) {
        if (source == null || source.isEmpty()) {
            return null;
        }
        
        // Try multiple formats in order of preference
        try {
            // First try space format (most common from frontend)
            return LocalDateTime.parse(source, SPACE_FORMATTER);
        } catch (Exception e) {
            try {
                // Try ISO format with 'T'
                return LocalDateTime.parse(source, ISO_FORMATTER);
            } catch (Exception ex) {
                throw new IllegalArgumentException("日期格式不正确，应该使用 yyyy-MM-dd HH:mm:ss 或 yyyy-MM-dd'T'HH:mm:ss 格式");
            }
        }
    }
}
