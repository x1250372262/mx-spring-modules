# mx-spring-excel

Excel 导入导出模块，基于 [Apache Fesod](https://fesod.apache.org/zh-cn/docs/) 封装，提供简洁的读写 API 和丰富的数据转换器。

## 功能

- **简单导入**：一行代码读取 Excel，自动收集转换错误
- **流式大批量导入**：分批回调处理，避免 OOM
- **导出到文件**：支持自定义 Sheet 名称
- **浏览器下载导出**：自动设置 Content-Type 和文件名编码
- **多 Sheet 导出**：一次导出多个 Sheet
- **模板填充导出**：基于模板文件填充数据
- **丰富的数据转换器**：时间戳、小数精度、百分比、布尔值、枚举、字符串去空格等，导入导出通用

## 依赖

```xml
<dependency>
    <groupId>com.mx.modules</groupId>
    <artifactId>mx-spring-excel</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 使用

### 1. 简单导入

```java
ResultBean<UserVO> result = ExcelUtil.read(file.getInputStream(), UserVO.class);
if (!result.getErrorInfoList().isEmpty()) {
    // 处理转换错误
}
List<UserVO> users = result.getResultData();
```

### 2. 流式大批量导入

```java
// 每 5000 条回调一次，避免 OOM
List<ErrorInfo> errors = ExcelUtil.readStream(inputStream, UserVO.class, batch -> {
    userService.saveBatch(batch);
}, 5000);
```

### 3. 导出到文件

```java
ExcelUtil.write("output.xlsx", UserVO.class, dataList);

// 自定义 Sheet 名称
ExcelUtil.write("output.xlsx", UserVO.class, dataList, "用户列表");
```

### 4. 浏览器下载导出

```java
ExcelUtil.writeResponse(response, "用户列表.xlsx", UserVO.class, dataList);
```

### 5. 多 Sheet 导出

```java
ExcelUtil.writeMultiSheet("report.xlsx", List.of(
    new SheetData<>("用户列表", UserVO.class, userList),
    new SheetData<>("订单列表", OrderVO.class, orderList)
));

// 多 Sheet 浏览器导出
ExcelUtil.writeMultiSheetResponse(response, "报表.xlsx", sheetDataList);
```

### 6. 模板填充导出

```java
ExcelUtil.writeByTemplate("template.xlsx", "output.xlsx", data);

// 模板浏览器导出
ExcelUtil.writeByTemplateResponse(response, "报表.xlsx", templateStream, data);
```

## 数据转换器

所有转换器**导入导出通用**，可通过 `@ExcelProperty` 注解或 `registerConverter` 注册使用。

### 日期 ↔ Date 转换

自动识别 Excel 中的各种日期格式（日期类型、数字时间戳、Excel序列日期、日期文本字符串），转为 Java `Date`：

```java
// Excel 中的日期、时间戳数字、日期文本 → 都能转为 Date
@ExcelProperty(value = "创建时间", converter = TimestampToDateConverter.class)
private Date createTime;
```

导出时将 Date 写为 Excel 日期类型。

### 日期 ↔ String 转换

自动识别 Excel 中的各种日期格式，统一输出为格式化字符串：

```java
// 默认 yyyy-MM-dd HH:mm:ss
@ExcelProperty(value = "创建时间", converter = TimestampToStringConverter.class)
private String createTime;

// 自定义格式（需通过 registerConverter 注册）
ExcelUtil.read(stream, UserVO.class, new TimestampToStringConverter("yyyy/MM/dd"));
```

导出时将字符串解析为 Excel 日期类型写入。

### 日期 ↔ Long 时间戳转换

自动识别 Excel 中的各种日期格式，转为毫秒时间戳（Long）：

```java
// Excel 日期类型/时间戳数字/日期文本 → 都能转为 Long 毫秒时间戳
@ExcelProperty(value = "创建时间", converter = DateToTimestampConverter.class)
private Long createTime;   // Excel "2024-01-01" → 1704067200000
```

导出时将时间戳写为 Excel 日期类型。

> **智能识别规则**：所有日期转换器都会自动判断 Excel 数字是时间戳（大数 ≥ 1万亿）还是 Excel 序列日期（小数），并支持 10+ 种常见日期文本格式解析。

### 小数精度控制

自动四舍五入到指定小数位数：

```java
@ExcelProperty(value = "金额", converter = DecimalScaleConverter.Scale2.class)
private Double amount;       // 保留2位小数

@ExcelProperty(value = "汇率", converter = DecimalScaleConverter.Scale4.class)
private BigDecimal rate;     // 保留4位小数
```

内置精度：`Scale0`（整数）、`Scale1` ~ `Scale4`、`Scale6`。

### 百分比转换

Excel 中的百分比文本（如 "85%"）与 Java 小数（0.85）互转：

```java
@ExcelProperty(value = "完成率", converter = NumberPercentConverter.class)
private Double completionRate;   // 0.85 ↔ "85%"
```

内置：`Percent0`（整数百分比）、`Percent2`（2位小数百分比）。

### 布尔值转换

支持 "是/否"、"Y/N"、"True/False"、"1/0" 与 Boolean 互转：

```java
@ExcelProperty(value = "状态", converter = BooleanStringConverter.YesNo.class)
private Boolean active;          // true ↔ "是"，false ↔ "否"

@ExcelProperty(value = "有效", converter = BooleanStringConverter.YN.class)
private Boolean valid;           // true ↔ "Y"，false ↔ "N"
```

内置：`YesNo`、`YN`、`TrueFalse`、`OneZero`。

### 字符串去空格

导入时自动去除前后空白：

```java
@ExcelProperty(value = "姓名", converter = TrimStringConverter.class)
private String name;
```

### 枚举转换

自动将 Excel 文本匹配为枚举值（支持 name 和 ordinal）：

```java
@ExcelProperty(value = "状态", converter = EnumStringConverter.class)
private UserStatus status;       // "ACTIVE" ↔ UserStatus.ACTIVE
```

### 全局注册转换器

```java
// 导入时注册
ExcelUtil.read(stream, UserVO.class, new TimestampToStringConverter("yyyy/MM/dd"));

// 导出时注册
ExcelUtil.write("output.xlsx", UserVO.class, dataList, "Sheet1", new DecimalScaleConverter(3));
```

## 模块结构

```
com.mx.spring.excel
├── bean/
│   ├── ErrorInfo.java          # 错误信息
│   ├── ResultBean.java         # 读取结果（数据+错误）
│   └── SheetData.java          # 多Sheet导出数据包装
├── converter/
│   ├── TimestampToDateConverter.java     # 日期智能识别 ↔ Date
│   ├── TimestampToStringConverter.java   # 日期智能识别 ↔ 格式化字符串
│   ├── DateToTimestampConverter.java     # 日期智能识别 ↔ Long时间戳
│   ├── DecimalScaleConverter.java        # 小数精度控制
│   ├── BooleanStringConverter.java       # 布尔值 ↔ 文本
│   ├── NumberPercentConverter.java       # 百分比 ↔ 小数
│   ├── TrimStringConverter.java          # 字符串去空格
│   └── EnumStringConverter.java          # 枚举 ↔ 文本
├── listener/
│   ├── DefaultReadListener.java          # 默认读取监听器
│   └── BatchReadListener.java            # 分批处理监听器
└── ExcelUtil.java                        # 统一工具入口
```
