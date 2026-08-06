package com.mx.spring.redis.stream;

import com.mx.spring.redis.RedisApi;
import org.junit.jupiter.api.MethodOrderer;
import org.junit.jupiter.api.Order;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestMethodOrder;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.redis.connection.stream.RecordId;
import org.springframework.test.context.ActiveProfiles;

import java.util.HashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * RedisStreamOps 集成测试（需要本地 Redis 运行）
 *
 * @Author: xujianpeng.
 * @Date 2026/8/6.
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class RedisStreamOpsTest {

    private static final String STREAM_KEY = "test:stream";
    private static final String GROUP_NAME = "test-group";
    private static final String CONSUMER_NAME = "test-consumer-1";
    private static RecordId lastRecordId;
    @Autowired
    private RedisApi redisApi;

    @Test
    @Order(2)
    void send() {
        Map<String, String> body = new HashMap<>();
        body.put("name", "test");
        body.put("value", "123");

        RecordId id = redisApi.sendStream(STREAM_KEY, body);
        assertThat(id).isNotNull();
        assertThat(id.getValue()).isNotNull();
        lastRecordId = id;
    }

    // ================= 消费组 =================

//    @Test
//    @Order(1)
//    void createGroup() {
//        try { redisApi.delete(STREAM_KEY); } catch (Exception ignored) {}
//
//        redisApi.createGroup(STREAM_KEY, GROUP_NAME);
//        // 重复创建不应抛异常
//        redisApi.createGroup(STREAM_KEY, GROUP_NAME);
//    }

    // ================= 发送消息 =================

    @SpringBootConfiguration
    @EnableAutoConfiguration
    @ComponentScan(basePackageClasses = RedisApi.class)
    static class TestConfig {
    }

}
