package com.mx.spring.modbus.cache;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

import java.util.concurrent.ConcurrentHashMap;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 单从站 Modbus 寄存器缓存。key = 寄存器地址，value = 16位寄存器数据。
 */
public class ModbusCache {

    private static final ConcurrentHashMap<Integer, Integer> REGISTER_MAP = new ConcurrentHashMap<>();

    public static void write(int address, int value) {
        REGISTER_MAP.put(address, value & 0xFFFF);
    }

    public static void write(int startAddress, ByteBuf buf) {
        byte[] data = new byte[buf.readableBytes()];
        buf.readBytes(data);
        write(startAddress, data);
    }

    public static void write(int startAddress, byte[] data) {
        for (int i = 0; i < data.length; i += 2) {
            int val = (data[i] & 0xFF) << 8;
            if (i + 1 < data.length) {
                val |= (data[i + 1] & 0xFF);
            }
            REGISTER_MAP.put(startAddress + i / 2, val);
        }
    }

    public static int read(int address) {
        return REGISTER_MAP.getOrDefault(address, 0);
    }

    public static byte[] read(int startAddress, int quantity) {
        ByteBuf buf = Unpooled.buffer(quantity * 2);
        for (int i = 0; i < quantity; i++) {
            buf.writeShort(read(startAddress + i));
        }
        byte[] result = new byte[buf.readableBytes()];
        buf.readBytes(result);
        buf.release();
        return result;
    }
}
