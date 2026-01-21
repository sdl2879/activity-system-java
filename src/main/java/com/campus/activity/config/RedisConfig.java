package com.campus.activity.config;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.impl.LaissezFaireSubTypeValidator;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

// Redis配置类（自定义RedisTemplate序列化规则，适配3.0+版本）
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        // 1. 构建ObjectMapper（保持原有配置）
        ObjectMapper mapper = new ObjectMapper();
        // 支持 Java8 日期时间类型
        mapper.registerModule(new JavaTimeModule());
        // 禁用日期转为时间戳，使用字符串格式
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        // 开启所有属性的可见性（保证私有字段可序列化）
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        // 开启类型信息（反序列化时识别对象类型）
        mapper.activateDefaultTyping(LaissezFaireSubTypeValidator.instance,
                ObjectMapper.DefaultTyping.NON_FINAL);

        // 2. 新版本写法：直接通过构造器传入ObjectMapper（替代弃用的setObjectMapper）
        Jackson2JsonRedisSerializer<Object> serializer = new Jackson2JsonRedisSerializer<>(mapper, Object.class);

        // 3. Key序列化器（保持不变）
        StringRedisSerializer stringSerializer = new StringRedisSerializer();

        // 配置序列化规则
        template.setKeySerializer(stringSerializer);          // Key采用字符串序列化
        template.setHashKeySerializer(stringSerializer);      // Hash Key采用字符串序列化
        template.setValueSerializer(serializer);              // Value采用JSON序列化
        template.setHashValueSerializer(serializer);          // Hash Value采用JSON序列化

        template.afterPropertiesSet();
        return template;
    }
}