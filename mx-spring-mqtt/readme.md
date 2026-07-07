# mx-spring-mqtt

基于 Eclipse Paho 的 MQTT 客户端模块，支持多客户端实例。

## 功能

- 多客户端实例管理
- 自动连接/重连
- SSL/TLS 支持
- 遗嘱消息
- 自定义回调

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-mqtt</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  mqtt:
    auto-init: true               # 自动初始化
    name: default|other           # | 分割多客户端名
    clients:
      default:
        url: tcp://127.0.0.1:1883
        client-id: mx-client
        username: admin
        password: 123456
        clean-session: false
        connection-timeout: 30
        keep-alive-interval: 60
        automatic-reconnection: false
        callback-class: com.xxx.MyCallback
      other:
        url: tcp://127.0.0.1:1883
        client-id: mx-client-2
```

## 使用

```java
@Autowired
private MqttClientManager clientManager;

// 发布消息
clientManager.publish("default", "/topic/test", "hello".getBytes(), 1, false);
```
