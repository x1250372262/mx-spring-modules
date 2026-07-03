package com.mx.spring.modbus;

import cn.hutool.core.util.StrUtil;
import com.digitalpetri.modbus.slave.ServiceRequestHandler;
import com.mx.spring.modbus.cache.ModbusCache;
import com.mx.spring.modbus.cache.SlaveModbusCache;
import com.mx.spring.modbus.config.ModbusConfig;
import com.mx.spring.modbus.handler.DefaultServiceRequestHandler;
import com.mx.spring.modbus.handler.MultiSlaveServiceRequestHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.SmartLifecycle;
import org.springframework.stereotype.Component;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Modbus TCP 从站操作模板，实现 SmartLifecycle 在启动时绑定端口。
 * <pre>{@code
 * @Autowired
 * private ModbusTemplate modbusTemplate;
 *
 * // 写入寄存器
 * modbusTemplate.writeRegister(0, 100);
 * modbusTemplate.writeRegisters(0, new byte[]{0x00, 0x64});
 * // 读取寄存器
 * int val = modbusTemplate.readRegister(0);
 * byte[] data = modbusTemplate.readRegisters(0, 10);
 * // 多从站模式
 * modbusTemplate.writeRegister(1, 0, 100);
 * }</pre>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class Modbus implements SmartLifecycle {

    private final ModbusConfig modbusConfig;

    private ModbusServer server;
    private volatile boolean running;

    // ==================== SmartLifecycle ====================

    @Override
    public void start() {
        if (!modbusConfig.isEnabled()) {
            log.info("Modbus 模块已禁用");
            return;
        }
        ServiceRequestHandler handler = resolveHandler();
        server = new ModbusServer(modbusConfig.getHost(), modbusConfig.getPort(), handler);
        if (modbusConfig.isAutoStart()) {
            server.start();
        }
        running = true;
    }

    @Override
    public void stop() {
        if (server != null) {
            server.stop();
        }
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    @Override
    public int getPhase() {
        return 0;
    }

    private ServiceRequestHandler resolveHandler() {
        String className = modbusConfig.getServiceRequestHandler();
        if (StrUtil.isNotBlank(className)) {
            try {
                Class<?> clazz = Class.forName(className);
                return (ServiceRequestHandler) clazz.getDeclaredConstructor().newInstance();
            } catch (Exception e) {
                log.error("ServiceRequestHandler 实例化失败: {}", className, e);
            }
        }
        return modbusConfig.isMultiSlave() ? new MultiSlaveServiceRequestHandler() : new DefaultServiceRequestHandler();
    }

    // ==================== 单从站 读/写 ====================

    public int readRegister(int address) {
        return ModbusCache.read(address);
    }

    public byte[] readRegisters(int address, int quantity) {
        return ModbusCache.read(address, quantity);
    }

    public void writeRegister(int address, int value) {
        ModbusCache.write(address, value);
    }

    public void writeRegisters(int address, byte[] data) {
        ModbusCache.write(address, data);
    }

    // ==================== 多从站 读/写 ====================

    public int readRegister(int slaveId, int address) {
        return SlaveModbusCache.read(slaveId, address);
    }

    public byte[] readRegisters(int slaveId, int address, int quantity) {
        return SlaveModbusCache.read(slaveId, address, quantity);
    }

    public void writeRegister(int slaveId, int address, int value) {
        SlaveModbusCache.write(slaveId, address, value);
    }

    public void writeRegisters(int slaveId, int address, byte[] data) {
        SlaveModbusCache.write(slaveId, address, data);
    }

    // ==================== 手动启停 ====================

    public void startServer() {
        if (server != null) {
            server.start();
        }
    }

    public void stopServer() {
        if (server != null) {
            server.stop();
        }
    }
}
