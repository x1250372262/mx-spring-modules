package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

import java.time.format.DateTimeFormatter;

/**
 * @Description: 通用日期 ↔ String 转换器，自动识别 Excel 中的各种日期格式，输出统一格式化字符串。
 * <p>导入时自动识别以下 Excel 格式：</p>
 * <ul>
 *   <li>Excel 日期类型（DATE）→ 格式化输出</li>
 *   <li>Excel 数字类型（NUMBER）→ 判断是时间戳还是 Excel 序列日期，格式化输出</li>
 *   <li>Excel 字符串类型（STRING）→ 解析后统一格式化输出</li>
 * </ul>
 * <p>导出时：将字符串解析为 Date 写入 Excel（Excel 可识别为日期）</p>
 * <p>默认格式：yyyy-MM-dd HH:mm:ss</p>
 * <pre>{@code
 * // 使用默认格式
 * @ExcelProperty(value = "创建时间", converter = TimestampToStringConverter.class)
 * private String createTime;
 *
 * // 使用自定义格式（通过 registerConverter 注册）
 * ExcelUtil.read(stream, VO.class, new TimestampToStringConverter("yyyy/MM/dd"));
 * }</pre>
 */
public class TimestampToStringConverter implements Converter<String> {

    private static final String DEFAULT_PATTERN = "yyyy-MM-dd HH:mm:ss";
    private final DateTimeFormatter formatter;

    public TimestampToStringConverter() {
        this.formatter = DateTimeFormatter.ofPattern(DEFAULT_PATTERN);
    }

    public TimestampToStringConverter(String pattern) {
        this.formatter = DateTimeFormatter.ofPattern(pattern);
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return String.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public String convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        return TimestampToDateConverter.DateConvertHelper.readAsFormattedString(
                cellData, globalConfiguration, formatter);
    }

    @Override
    public WriteCellData<?> convertToExcelData(String value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null || value.trim().isEmpty()) {
            return new WriteCellData<>("");
        }
        // 写为格式化字符串，避免 Excel 显示为序列号
        return new WriteCellData<>(value.trim());
    }
}
