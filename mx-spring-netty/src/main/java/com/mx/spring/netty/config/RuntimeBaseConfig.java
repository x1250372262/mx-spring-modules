package com.mx.spring.netty.config;

import com.mx.spring.netty.heart.AbstractHeartBeatHandler;
import lombok.Data;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 */
@Data
public class RuntimeBaseConfig {

    private Integer readerIdleTime;

    private Integer writerIdleTime;

    private Integer allIdleTime;

    private AbstractHeartBeatHandler heartHandler;

    private IOptionConfig optionConfig;

    private IHandlerConfig handlerConfig;
}
