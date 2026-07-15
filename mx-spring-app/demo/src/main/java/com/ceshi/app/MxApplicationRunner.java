package com.ceshi.app;

import com.mx.spring.netty.Netty;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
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

    private final Netty netty;

    @Override
    public void run(ApplicationArguments args) throws Exception {
//        netty.websocketManager().start();
    }
}
