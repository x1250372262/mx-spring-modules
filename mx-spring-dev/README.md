# mx-spring-dev

核心基础模块，所有其他模块的基石。

## 功能

- **MxResult**：统一 API 响应格式，链式调用
- **GlobalExceptionHandler**：全局异常处理，覆盖常见异常类型
- **Code / ICode**：标准化错误码体系
- **FormatRequestInterceptor**：请求日志记录和耗时统计
- **RestUrlUtil**：启动时打印所有 REST 端点
- **分页支持**：PageBean、PageDTO、Pages
- **BeanUtil**：对象属性复制和列表转换
- **JsonUtil**：JSON 序列化/反序列化，支持大数字安全序列化
- **BigNumberSerializer**：Long/BigInteger 超出 JS 安全范围自动转字符串
- **JacksonConfig**：统一 Jackson 配置（时间格式、数字序列化）
- **CorsConfig**：全局 CORS 跨域配置
- **IpRegionUtil**：基于 ip2region 的 IP 归属地解析
- **WebUtil**：Request/Response/Session 工具类
- **DateUtil**：时间常量和格式化工具
- **校验注解**：@VJson（JSON 格式校验）、@VXss（XSS 防护）
- **MxException**：自定义运行时异常

## 依赖

```xml

<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-dev</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

```yaml
mx:
  config:
    print-rest-url: true   # 启动时打印 REST 接口列表
    format-request: true   # 记录请求日志和耗时
```

## 包结构

```
com.mx.spring.dev
├── code/           # 错误码
├── config/         # Jackson / CORS 配置
├── constants/      # 系统常量
├── exception/      # 全局异常处理
├── result/         # 统一返回 MxResult
├── serializer/     # 大数字序列化
└── support/
    ├── format/     # 请求日志拦截器
    ├── ip2region/  # IP 归属地
    ├── page/       # 分页支持
    ├── resturl/    # REST URL 打印
    └── validate/   # 校验注解
```
