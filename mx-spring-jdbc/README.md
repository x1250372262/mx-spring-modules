# mx-spring-jdbc

MyBatis-Plus 集成模块，提供动态多数据源支持。

## 功能

- **MybatisPlusConfig**：自动注册分页插件、乐观锁、防全表更新/删除
- **MxBaseMapper**：增强 BaseMapper，提供便捷的批量插入/更新、VO 查询
- **PageHelper**：应用层 PageBean 与 MyBatis-Plus Page 互转
- **MpBeanUtil**：MyBatis-Plus 分页结果转 Pages
- **@ClickHouse**：语义化注解，等价于 `@DS("clickHouse")`

## 依赖

```xml

<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-jdbc</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置示例

```yaml
spring:
  datasource:
    dynamic:
      primary: mysql
      strict: true
      datasource:
        mysql:
          driver-class-name: com.mysql.cj.jdbc.Driver
          url: jdbc:mysql://localhost:3306/your_db
          username: root
          password: your_password
        clickHouse:
          driver-class-name: com.clickhouse.jdbc.ClickHouseDriver
          url: jdbc:clickhouse://localhost:8123/your_db
```

## 使用示例

### Mapper 继承 MxBaseMapper

```java
@Mapper
public interface UserMapper extends MxBaseMapper<User> {
}
```

### 分页查询

```java
Page<User> page = PageHelper.in(pageBean);
Page<User> result = userMapper.selectPage(page, null);
Pages<UserVO> pages = PageHelper.out(result, UserVO::new);
```

### ClickHouse 数据源切换

```java
@ClickHouse
public interface StatsMapper extends MxBaseMapper<Stats> {
}
```

## 包结构

```
com.mx.spring.jdbc
├── clickhouse.annotation/   # @ClickHouse 注解
└── mybatis.plus/
    ├── config/              # MybatisPlusConfig
    ├── page/                # PageHelper
    └── util/                # MpBeanUtil
```
