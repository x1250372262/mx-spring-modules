# mx-spring-mqtt

MQTT 客户端模块，基于 Eclipse Paho，支持多实例客户端管理和 Spring 生命周期。

## 功能

- **多实例**：同时管理多个 MQTT 客户端连接（连接不同 Broker）
- **生命周期管理**：自动初始化、连接/断开/销毁
- **事件驱动**：通过 Spring Event 发布 MQTT 连接/断开/消息事件
- **遗嘱消息**：支持 LWT（Last Will Testament）
- **SSL/TLS**：支持双向证书认证
- **动态管理**：运行时添加/移除客户端
- **智能 ClientId**：支持 `{uuid}` 和 `{time}` 占位符自动生成
- **手动确认**：支持手动消息确认模式
- **QoS 0/1/2**：支持三种服务质量等级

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
    enabled: true
    auto-init: false              # 是否启动后自动连接所有客户端
    name: default|other           # 客户端名称列表，| 分割

    default:
      url: tcp://127.0.0.1:1883
      client-id: mqttClientId-{uuid}
      username: admin
      password: 123456
      clean-session: true         # false 时可接收离线消息
      connection-timeout: 30      # 连接超时（秒）
      keep-alive-interval: 60     # 心跳间隔（秒）
      max-inflight: 10            # 最大空中消息数
      version: 3.1.1              # MQTT 版本：3.1 / 3.1.1
      automatic-reconnection: false
      reconnect-delay: 128000     # 重连最大延迟（毫秒）
```

### SSL 配置

```yaml
mx:
  mqtt:
    default:
      url: ssl://127.0.0.1:8883
      ssl:
        enabled: true
        truststore: /path/to/truststore.jks
        truststore-password: password
        truststore-type: JKS
        keystore: /path/to/keystore.jks
        keystore-password: password
        keystore-type: JKS
        protocol: TLSv1.2
```

### 遗嘱消息

```yaml
mx:
  mqtt:
    default:
      will:
        enabled: true
        topic: /client/will
        payload: offline
        qos: 1
        retained: false
```

## 使用示例

### 获取客户端并操作

```java
@Autowired
private MqttManager mqttManager;

// 获取默认客户端
MqttClientWrapper client = mqttManager.get();

// 订阅
client.subscribe("/topic/test", 1);

// 发布
client.publish("/topic/test", "Hello MQTT", 1, false);

// 取消订阅
client.unsubscribe("/topic/test");

// 断开
client.disconnect();
```

### 监听 MQTT 事件

```java
@Component
public class MqttEventListener {
    @EventListener
    public void onMqttEvent(MqttEvent event) {
        switch (event.getType()) {
            case CONNECTED -> log.info("MQTT 已连接: {}", event.getClientName());
            case DISCONNECTED -> log.info("MQTT 已断开: {}", event.getClientName());
            case MESSAGE_ARRIVED -> log.info("收到消息: {}", event.getMessage());
        }
    }
}
```

### 动态添加客户端

```java
MqttConfig.ClientConfig config = new MqttConfig.ClientConfig();
config.setUrl("tcp://127.0.0.1:1885");
config.setClientId("dynamic-client");

mqttManager.addAndConnect("dynamic", config, null);
```

### 自定义回调

实现 `MqttCallbackAdapter`，配置中指定 `callback-class: com.example.MyMqttCallback`

## 包结构

```
com.mx.spring.mqtt
├── MqttManager.java              # 客户端管理器
├── MqttClientWrapper.java        # 客户端包装器
├── MqttContext.java              # MQTT 上下文
├── MqttEvent.java                # MQTT 事件
├── callback/
│   ├── MqttCallbackAdapter.java  # 回调适配器
│   └── DefaultMqttCallback.java  # 默认空回调
├── config/
│   └── MqttConfig.java           # 配置属性
└── enums/                        # QosEnum
```
