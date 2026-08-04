# mx-spring-maven-plugin

代码生成 Maven 插件，根据数据库表自动生成实体类 + Mapper。

## 配置

在 pom.xml 中配置：

```xml
<plugin>
    <groupId>org.apache.maven.plugins</groupId>
    <artifactId>maven-compiler-plugin</artifactId>
    <version>3.11.0</version>
    <configuration>
        <source>${maven.compiler.source}</source>
        <target>${maven.compiler.target}</target>
        <encoding>${project.build.sourceEncoding}</encoding>
        <parameters>true</parameters>
        <annotationProcessorPaths>
            <path>
                <groupId>org.projectlombok</groupId>
                <artifactId>lombok</artifactId>
                <version>1.18.46</version>
            </path>
        </annotationProcessorPaths>
    </configuration>
</plugin>
<plugin>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-maven-plugin</artifactId>
    <version>1.0.0</version>
    <configuration>
        <datasource>
            <url>jdbc:mysql://localhost:3306/db</url>
            <username>root</username>
            <password>123456</password>
        </datasource>
        <entity>
            <dbName>my_db</dbName>
            <packageName>com.xxx.model</packageName>
            <tableList>mx_user|mx_order</tableList>
            <generateMapper>true</generateMapper>
        </entity>
        <mapper>
            <packageName>com.xxx.mapper</packageName>
            <xmlPath>mybatis/mapper/</xmlPath>
        </mapper>
    </configuration>
</plugin>
```

## 使用

```bash
mvn mx-spring:generate
```
