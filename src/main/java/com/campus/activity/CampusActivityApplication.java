package com.campus.activity;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 校园智能活动推荐系统 - 主启动类
 *
 * 本类是 Spring Boot 应用的入口点。
 * 系统核心功能包括：
 * 1. 用户画像分析：基于院系、专业、兴趣标签及历史行为数据。
 * 2. 智能推荐引擎：根据用户特征匹配最合适的校园活动（学术、文体、志愿等）。
 * 3. 活动全流程管理：发布、审核、报名、签到、评价。
 * 4. 消息通知：实时推送活动更新和审核结果。
 *
 * @author Campus Dev Team
 * @version 1.0.0
 */
@SpringBootApplication
// @MapperScan 注解：指定 MyBatis-Plus 的 Mapper 接口扫描路径
// 系统将自动扫描 "com.campus.activity.mapper" 包下的所有接口，并生成代理对象用于数据库操作
@MapperScan("com.campus.activity.mapper")
public class CampusActivityApplication {

    /**
     * 程序主入口方法
     *
     * @param args 命令行启动参数，可用于传递环境配置（如 --server.port=8081）
     */
    public static void main(String[] args) {
        // 启动 Spring Boot 应用
        // 1. 创建 ApplicationContext 容器
        // 2. 扫描并注册所有 Bean (Controller, Service, Mapper, Config 等)
        // 3. 启动内嵌的 Tomcat 服务器
        // 4. 初始化数据库连接池和 Redis 连接
        SpringApplication.run(CampusActivityApplication.class, args);

        // 控制台输出启动成功提示，便于开发人员确认服务状态
        System.out.println("==================================================");
        System.out.println("   校园智能活动推荐系统 (Campus Intelligent Activity) 启动成功!");
        System.out.println("   推荐引擎已就绪，等待用户请求...");
        System.out.println("==================================================");
    }
}