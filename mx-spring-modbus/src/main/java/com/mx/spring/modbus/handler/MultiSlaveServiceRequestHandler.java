package com.mx.spring.modbus.handler;

import com.digitalpetri.modbus.requests.ReadHoldingRegistersRequest;
import com.digitalpetri.modbus.requests.WriteMultipleRegistersRequest;
import com.digitalpetri.modbus.requests.WriteSingleRegisterRequest;
import com.digitalpetri.modbus.responses.ReadHoldingRegistersResponse;
import com.digitalpetri.modbus.responses.WriteMultipleRegistersResponse;
import com.digitalpetri.modbus.responses.WriteSingleRegisterResponse;
import com.digitalpetri.modbus.slave.ServiceRequestHandler;
import com.mx.spring.modbus.cache.SlaveModbusCache;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.util.ReferenceCountUtil;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 多从站 ServiceRequestHandler，通过 service.getUnitId() 区分从站，使用 SlaveModbusCache。
 */
public class MultiSlaveServiceRequestHandler implements ServiceRequestHandler {

    @Override
    public void onReadHoldingRegisters(ServiceRequest<ReadHoldingRegistersRequest, ReadHoldingRegistersResponse> service) {
        ReadHoldingRegistersRequest request = service.getRequest();
        int slaveId = service.getUnitId();
        int address = request.getAddress();
        int quantity = request.getQuantity();

        ByteBuf buf = Unpooled.buffer(quantity * 2);
        for (int i = 0; i < quantity; i++) {
            buf.writeShort(SlaveModbusCache.read(slaveId, address + i));
        }
        service.sendResponse(new ReadHoldingRegistersResponse(buf));
        buf.release();
        ReferenceCountUtil.release(request);
    }

    @Override
    public void onWriteSingleRegister(ServiceRequest<WriteSingleRegisterRequest, WriteSingleRegisterResponse> service) {
        WriteSingleRegisterRequest request = service.getRequest();
        int slaveId = service.getUnitId();
        int address = request.getAddress();
        int value = request.getValue();

        SlaveModbusCache.write(slaveId, address, value);
        service.sendResponse(new WriteSingleRegisterResponse(address, value));
        ReferenceCountUtil.release(request);
    }

    @Override
    public void onWriteMultipleRegisters(ServiceRequest<WriteMultipleRegistersRequest, WriteMultipleRegistersResponse> service) {
        WriteMultipleRegistersRequest request = service.getRequest();
        int slaveId = service.getUnitId();
        int address = request.getAddress();
        int quantity = request.getQuantity();
        ByteBuf values = request.getValues();

        SlaveModbusCache.write(slaveId, address, values);
        service.sendResponse(new WriteMultipleRegistersResponse(address, quantity));
        ReferenceCountUtil.release(request);
    }
}
