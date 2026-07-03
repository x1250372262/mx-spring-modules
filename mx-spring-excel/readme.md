# mx-spring-excel

Excel 导入导出模块，基于 EasyExcel 和 Jxls 模板引擎。

## 功能

- **Excel 导入**：基于 EasyExcel，支持大批量数据导入，自动数据转换和错误收集
- **错误追踪**：导入时的类型转换错误会记录行号、列号、原始数据
- **Jxls 模板导出**：基于 Jxls 模板引擎，支持复杂报表导出
- **导出方式**：单文件导出、HTTP 响应流式输出、批量导出到 ZIP 压缩包
- **内置函数库**：日期格式化、数字格式化、三元判断、中文大写金额、空值处理等

## 依赖

```xml

<dependency>
    <groupId>com.mx.srping</groupId>
    <artifactId>mx-spring-excel</artifactId>
    <version>1.0.0</version>
</dependency>
```

## 配置

无需额外配置。

## 使用示例

### Excel 导入

```java
@PostMapping("/import")
public MxResult importUsers(@RequestParam("file") MultipartFile file) throws Exception {
    ResultBean<UserVO> result = ExcelImportUtil.read(file, UserVO.class);

    if (!result.getErrorInfoList().isEmpty()) {
        for (ErrorInfo error : result.getErrorInfoList()) {
            log.warn("第{}行第{}列数据转换失败: {}", error.getRowIndex(), error.getColumnIndex(), error.getCellData());
        }
    }

    List<UserVO> users = result.getResultData();
    return MxResult.ok(users);
}
```

### Jxls 模板导出

```java
@GetMapping("/export")
public void export(HttpServletResponse response) throws Exception {
    List<User> users = userService.list();

    JxlsExportHelper.create("/templates/user_report.xlsx")
        .put("users", users)
        .put("title", "用户列表")
        .put("funcs", new JxlsUtil())
        .exportTo(response, "用户列表.xlsx");
}
```

### 模板中使用内置函数

在 Jxls 模板的 Excel 单元格中：

```
${funcs:formatDate(createTime, "yyyy-MM-dd HH:mm:ss")}
${funcs:formatNow("yyyy-MM-dd")}
${funcs:formatNumber(amount, "#,##0.00")}
${funcs:iif(status == 1, "启用", "禁用")}
${funcs:toChineseAmount(total)}
${funcs:defaultIfNull(remark, "-")}
${funcs:round(price, 2)}
${funcs:join(tags, "、")}
```

## 包结构

```
com.mx.spring.excel
├── ExcelImportUtil.java         # EasyExcel 导入工具
├── bean/
│   ├── ErrorInfo.java           # 导入错误信息
│   └── ResultBean.java          # 导入结果封装
└── jxls/
    ├── JxlsExportHelper.java    # Jxls 导出助手
    └── JxlsUtil.java            # Jxls 模板函数库
```
