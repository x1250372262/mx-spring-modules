package com.mx.spring.modbus;

import com.digitalpetri.modbus.slave.ModbusTcpSlave;
import com.digitalpetri.modbus.slave.ModbusTcpSlaveConfig;
import com.digitalpetri.modbus.slave.ServiceRequestHandler;
import lombok.extern.slf4j.Slf4j;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Modbus TCP 从站服务器，封装 digitalpetri 的 ModbusTcpSlave。
 */
@Slf4j
public class ModbusServer {

    private final String host;
    private final int port;
    private final ServiceRequestHandler handler;
    private volatile ModbusTcpSlave slave;

    public ModbusServer(String host, int port, ServiceRequestHandler handler) {
        this.host = host;
        this.port = port;
        this.handler = handler;
    }

    public void start() {
        ModbusTcpSlaveConfig config = new ModbusTcpSlaveConfig.Builder().build();
        slave = new ModbusTcpSlave(config);
        slave.setRequestHandler(handler);
        try {
            slave.bind(host, port).get();
            log.info("Modbus TCP 从站启动成功: {}:{}", host, port);
        } catch (Exception e) {
            log.error("Modbus TCP 从站启动失败: {}:{}", host, port, e);
        }
    }

    public void stop() {
        if (slave != null) {
            try {
                slave.shutdown();
                log.info("Modbus TCP 从站已停止: {}:{}", host, port);
            } catch (Exception e) {
                log.error("Modbus TCP 从站停止失败", e);
            }
        }
    }
}
