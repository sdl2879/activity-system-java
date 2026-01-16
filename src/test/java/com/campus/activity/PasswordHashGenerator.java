package com.campus.activity;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class PasswordHashGenerator {
    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        
        // 生成 admin123 的哈希
        String admin123Hash = encoder.encode("admin123");
        System.out.println("admin123 hash: " + admin123Hash);
        
        // 验证
        System.out.println("Verify admin123: " + encoder.matches("admin123", admin123Hash));
        
        // 验证原来数据库里的哈希
        String oldHash = "$2a$10$XwQegPdfmQ/.WWd8NJ1oGO6uqPjpZlkmvRNn25RH5xJuQfWbDvUEi";
        System.out.println("Verify old hash with admin123: " + encoder.matches("admin123", oldHash));
    }
}
