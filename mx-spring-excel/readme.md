# mx-spring-excel

Excel 导入导出模块。

## 功能

- EasyExcel 导入导出
- Jxls 模板导出
- 大文件流式处理

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-excel</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 使用

```java
// 导出
EasyExcel.write(response.getOutputStream(), OrderVO.class)
    .sheet("订单")
    .doWrite(dataList);

// 导入
EasyExcel.read(file.getInputStream(), OrderVO.class, listener).sheet().doRead();
```
