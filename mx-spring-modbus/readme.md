# mx-spring-modbus

Modbus TCP 从站模块。

## 功能

- Modbus TCP 从站服务
- 多从站模式
- 自动启动/停止

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-modbus</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  modbus:
    enabled: true
    auto-start: true
    host: 0.0.0.0
    port: 502
    multi-slave: false
```
