# mx-spring-maven-plugin

代码生成 Maven 插件，根据数据库表结构自动生成 MyBatis-Plus Entity 实体类、Mapper 接口和 XML 映射文件。

## 功能

- **实体类生成**：根据 MySQL 表结构生成带注解的实体类（Lombok + MyBatis-Plus）
- **Mapper 生成**：生成继承 `MxBaseMapper` 的 Mapper 接口
- **XML 生成**：生成 MyBatis XML 映射文件（ResultMap + BaseColumnList）
- **表前缀去除**：自动去除表前缀生成类名（如 `sft_user` → `User`）
- **表过滤**：支持指定生成表列表和排除表列表
- **主键策略**：支持 AUTO / ASSIGN_ID / ASSIGN_UUID / INPUT / NONE
- **Freemarker 模板**：基于模板生成，可自定义模板

## 配置

配置前缀为 `mx.plugin`，在项目的 `src/main/resources/application.yml` 中配置：

```yaml
mx:
  plugin:
    # 数据库连接（必填）
    datasource:
      driver-class-name: com.mysql.cj.jdbc.Driver
      url: jdbc:mysql://localhost:3306/dbName?autoReconnect=true&allowPublicKeyRetrieval=true&characterEncoding=utf-8&useUnicode=true&serverTimezone=Asia/Shanghai
      username: root
      password: root123

    # 实体生成配置
    entity:
      db-name: dbName                     # 数据库名称（必填）
      package-name: com.example.model     # 实体类包名（必填）
      id-type: AUTO                       # 主键策略，默认 INPUT
      table-prefix: t_|sys_               # 表名前缀，| 分割
      table-list: user|role|menu          # 要生成的表，| 分割，留空 = 全部
      table-exclude-list: flyway_         # 排除的表，| 分割
      generate-mapper: true               # 是否同时生成 Mapper

    # Mapper 配置（generate-mapper=true 时必填）
    mapper:
      package-name: com.example.mapper    # Mapper 包名（必填）
      xml-path: mybatis/mapper/           # XML 输出路径
```

## 使用方式

### 1. 在 pom.xml 中引入插件

```xml
<build>
    <plugins>
        <plugin>
            <groupId>com.mx.modules</groupId>
            <artifactId>mx-spring-maven-plugin</artifactId>
            <version>1.0.0</version>
        </plugin>
    </plugins>
</build>
```

### 2. 执行生成命令

```bash
mvn mx:entity
```

### 3. 生成的代码结构

```
src/main/java/com/example/model/
├── User.java           # 实体类（含 @TableName, @TableId, @TableField）
└── Role.java

src/main/java/com/example/mapper/
├── IUserMapper.java    # Mapper 接口（继承 MxBaseMapper）
└── IRoleMapper.java

src/main/resources/mybatis/mapper/
├── UserMapper.xml      # MyBatis XML 映射文件
└── RoleMapper.xml
```

### 主键策略说明

| 策略 | 说明 |
|------|------|
| AUTO | 数据库自增 |
| ASSIGN_ID | 雪花算法 |
| ASSIGN_UUID | 32 位 UUID |
| INPUT | 手动设置 |
| NONE | 无主键策略 |

## 包结构

```
com.mx.maven
├── bean/                   # Attr, ColumnInfo, TableMeta
├── constants/              # 模板路径常量
├── generator/
│   ├── BaseGeneratorMojo.java  # Mojo 基类
│   └── EntityGeneratorMojo.java  # 实体生成 Mojo
└── util/                   # DbUtil, ModelUtil, PrintUtil, YmlUtil
```
