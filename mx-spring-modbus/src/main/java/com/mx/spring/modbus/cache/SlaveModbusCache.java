package com.mx.spring.modbus.cache;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 多从站 Modbus 寄存器缓存。slaveId -> (地址 -> 16位寄存器数据)。
 */
public class SlaveModbusCache {

    private static final ConcurrentHashMap<Integer, ConcurrentHashMap<Integer, Integer>> SLAVE_MAP = new ConcurrentHashMap<>();

    private static ConcurrentHashMap<Integer, Integer> getRegisterMap(int slaveId) {
        return SLAVE_MAP.computeIfAbsent(slaveId, k -> new ConcurrentHashMap<>());
    }

    public static void write(int slaveId, int address, int value) {
        getRegisterMap(slaveId).put(address, value & 0xFFFF);
    }

    public static void write(int slaveId, int startAddress, ByteBuf buf) {
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        write(slaveId, startAddress, data);
    }

    public static void write(int slaveId, int startAddress, byte[] data) {
        Map<Integer, Integer> map = getRegisterMap(slaveId);
        for (int i = 0; i < data.length; i += 2) {
            int val = (data[i] & 0xFF) << 8;
            if (i + 1 < data.length) {
                val |= (data[i + 1] & 0xFF);
            }
            map.put(startAddress + i / 2, val);
        }
    }

    public static int read(int slaveId, int address) {
        return getRegisterMap(slaveId).getOrDefault(address, 0);
    }

    public static byte[] read(int slaveId, int startAddress, int quantity) {
        ByteBuf buf = Unpooled.buffer(quantity * 2);
        Map<Integer, Integer> map = getRegisterMap(slaveId);
        for (int i = 0; i < quantity; i++) {
            buf.writeShort(map.getOrDefault(startAddress + i, 0));
        }
        byte[] result = new byte[buf.readableBytes()];
        buf.readBytes(result);
        buf.release();
        return result;
    }
}
