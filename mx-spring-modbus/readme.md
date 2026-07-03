# mx-spring-modbus

Modbus TCP 从站模块，基于 digitalpetri Modbus，集成 Spring Boot 生命周期。

## 功能

- **Modbus TCP 从站**：模拟 Modbus TCP 从站设备，响应主站请求
- **单/多从站**：支持单一从站和多从站（Multi-Slave）两种模式
- **自动启动**：应用启动后自动开启 Modbus 服务
- **保持寄存器读写**：内置 `ModbusCache` 管理寄存器/线圈数据
- **自定义处理**：实现 `ServiceRequestHandler` 自定义读写逻辑

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-modbus</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  modbus:
    enabled: true
    auto-start: true              # 是否启动后自动启动服务
    host: 0.0.0.0                 # 监听地址
    port: 502                     # 监听端口（Modbus 标准端口）
    multi-slave: false            # 是否启用多从站模式
    # 自定义 ServiceRequestHandler（全限定类名）
    # service-request-handler: com.example.MyModbusHandler
```

## 使用示例

### 基本读写

```java
@Autowired
private Modbus modbus;

// 写入保持寄存器
modbus.writeRegister(0, 1234);

// 读取保持寄存器
int value = modbus.readRegister(0);
```

### 自定义请求处理器

```java
public class MyModbusHandler extends DefaultServiceRequestHandler {

    public MyModbusHandler(ModbusCache cache) {
        super(cache);
    }

    @Override
    public void onReadHoldingRegisters(ServiceRequest<ReadHoldingRegistersRequest> request) {
        int address = request.getRequest().getAddress();
        int quantity = request.getRequest().getQuantity();
        byte[] data = readFromDevice(address, quantity);
        request.sendResponse(new ReadHoldingRegistersResponse(data));
    }

    @Override
    public void onWriteSingleRegister(ServiceRequest<WriteSingleRegisterRequest> request) {
        int address = request.getRequest().getAddress();
        int value = request.getRequest().getValue();
        writeToDevice(address, value);
        request.sendResponse(new WriteSingleRegisterResponse(address, value));
    }
}
```

配置中指定：
```yaml
mx:
  modbus:
    service-request-handler: com.example.MyModbusHandler
```

## 包结构

```
com.mx.spring.modbus
├── ModbusServer.java                     # Modbus 服务端
├── cache/
│   ├── ModbusCache.java                  # 缓存接口
│   └── SlaveModbusCache.java             # 从站缓存实现
├── config/
│   └── ModbusConfig.java                 # 配置属性
└── handler/
    ├── DefaultServiceRequestHandler.java # 默认请求处理器
    └── MultiSlaveServiceRequestHandler.java  # 多从站请求处理器
```
