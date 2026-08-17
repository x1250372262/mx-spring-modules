package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;

/**
 * @Description: 通用日期 ↔ Long 时间戳转换器，自动识别 Excel 中的各种日期格式。
 * <p>导入时自动识别以下 Excel 格式，转为毫秒时间戳：</p>
 * <ul>
 *   <li>Excel 日期类型（DATE）→ 转为时间戳</li>
 *   <li>Excel 数字类型（NUMBER）→ 大数为时间戳直接使用，小数为 Excel 序列日期转为时间戳</li>
 *   <li>Excel 字符串类型（STRING）→ 解析日期文本或纯数字，转为时间戳</li>
 * </ul>
 * <p>导出时：将时间戳写为 Excel 日期类型</p>
 * <pre>{@code
 * // 使用示例：Java 字段为 Long 类型（存储时间戳）
 * @ExcelProperty(value = "创建时间", converter = DateToTimestampConverter.class)
 * private Long createTime;  // Excel "2024-01-01" → 1704067200000
 * }</pre>
 */
public class DateToTimestampConverter implements Converter<Long> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Long.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Long convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                  GlobalConfiguration globalConfiguration) {
        return TimestampToDateConverter.DateConvertHelper.readAsTimestamp(cellData, globalConfiguration);
    }

    private static final DateTimeFormatter DEFAULT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    @Override
    public WriteCellData<?> convertToExcelData(Long value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        // 写为格式化字符串，避免 Excel 显示为序列号
        return new WriteCellData<>(DEFAULT_FORMATTER.format(Instant.ofEpochMilli(value)));
    }
}
