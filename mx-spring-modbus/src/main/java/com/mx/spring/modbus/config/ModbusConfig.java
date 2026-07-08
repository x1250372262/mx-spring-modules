package com.mx.spring.modbus.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Modbus 配置属性，前缀 {@code mx.modbus}。
 * <pre>{@code
 * mx:
 *   modbus:
 *     enabled: true
 *     auto-start: true
 *     host: 0.0.0.0
 *     port: 502
 *     multi-slave: false
 *     service-request-handler: com.example.MyModbusHandler
 * }</pre>
 */
@Data
@Component
@ConfigurationProperties(prefix = "mx.modbus")
public class ModbusConfig {

    /**
     * 是否启用
     */
    private boolean enabled = true;

    /**
     * 是否在启动后自动启动服务
     */
    private boolean autoStart = true;

    /**
     * 监听地址
     */
    private String host = "0.0.0.0";

    /**
     * 监听端口
     */
    private int port = 502;

    /**
     * 是否启用多从站模式
     */
    private boolean multiSlave = false;

    /**
     * 自定义 ServiceRequestHandler 全限定类名，默认根据 multiSlave 自动选择
     */
    private String serviceRequestHandler;
}
