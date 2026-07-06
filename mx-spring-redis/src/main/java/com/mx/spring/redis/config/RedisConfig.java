package com.mx.spring.redis.config;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import com.fasterxml.jackson.databind.jsontype.PolymorphicTypeValidator;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializer;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @description: Redis 配置
 */
@AutoConfiguration
@AutoConfigureAfter(RedisAutoConfiguration.class)
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory factory,
                                                       List<Module> jacksonModules) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();

        template.setKeySerializer(RedisSerializer.string());
        template.setHashKeySerializer(RedisSerializer.string());

        GenericJackson2JsonRedisSerializer jsonSerializer = createSerializer(jacksonModules);
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.setConnectionFactory(factory);
        template.afterPropertiesSet();
        return template;
    }

    /**
     * 创建 JSON 序列化器，自动注册所有 Spring 托管的 Jackson Module
     * <p>
     * 安全说明：activateDefaultTyping 允许通过 JSON 中的 @class 字段指定反序列化类型，
     * 前提是攻击者能直接写入 Redis。只要 Redis 部署在内网且不暴露到公网，风险可控。
     */
    private GenericJackson2JsonRedisSerializer createSerializer(List<Module> jacksonModules) {
        PolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .build();

        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.activateDefaultTyping(ptv, ObjectMapper.DefaultTyping.NON_FINAL);

        jacksonModules.forEach(objectMapper::registerModule);

        return new GenericJackson2JsonRedisSerializer(objectMapper);
    }
}
