# mx-spring-netty

Netty 网络通信模块，支持 TCP Server/Client 和 WebSocket。

## 功能

- **TCP Server**：多实例 TCP 服务器，可配置 ChannelOption
- **TCP Client**：多实例 TCP 客户端，支持断线自动重连
- **WebSocket Server**：内置路由映射，支持自定义 Handler
- 内置心跳检测（IdleStateHandler）
- 连接管理和消息发送 API
- Spring SmartLifecycle 自动管理生命周期
- 可扩展的 Handler / Option 配置接口

## 依赖

```xml

<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-netty</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  netty:
    server:
      server1:
        host: 0.0.0.0
        port: 8888
    client:
      client1:
        remote-address: 127.0.0.1:8888
        reconnect:
          enabled: true
          max-attempts: 10
          interval: 5000
    websocket:
      port: 8756
      mapping: /websocket
```

## 使用示例

```java
@Autowired
private Netty netty;

// 发送消息到指定客户端
netty.serverManager().get("server1")
    .sendStrDirect("client-001", "Hello");

// WebSocket Handler
@MxWebsocket(mapping = "/chat")
public class ChatHandler extends AbstractWebsocketHandler {
    @Override
    public void onMessage(ChannelHandlerContext ctx, TextWebSocketFrame frame) {
        sendMessage(ctx, "Echo: " + frame.text());
    }
}
```

## 包结构

```
com.mx.spring.netty
├── annotation/     # @MxWebsocket
├── bean/           # ClientContext, RemoteAddress
├── config/         # 配置属性 + 可扩展接口
├── connection/     # 连接管理 + 重连
├── heart/          # 心跳处理
├── impl/           # NettyServer, NettyClient, NettyWebsocket
├── manager/        # 多实例管理器
└── websocket/      # WebSocket Handler 接口
```
