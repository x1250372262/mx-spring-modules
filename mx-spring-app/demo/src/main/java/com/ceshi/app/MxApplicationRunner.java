package com.ceshi.app;

import com.mx.spring.dev.support.json.JSON;
import com.mx.spring.netty.Netty;
import com.mx.spring.redis.RedisApi;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.data.redis.connection.stream.MapRecord;
import org.springframework.data.redis.stream.StreamListener;
import org.springframework.stereotype.Component;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/7.
 * @Time: 11:31.
 * @Description:
 */
@Component
@Slf4j
@RequiredArgsConstructor
public class MxApplicationRunner implements ApplicationRunner {

//    private final Netty netty;

    private final RedisApi redisApi;

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        netty.websocketManager().start();
        redisApi.addStreamListener("mx:stream", "mx", "mx-test", message -> {
            log.info(JSON.toJSONString(message));
        });
    }
}
