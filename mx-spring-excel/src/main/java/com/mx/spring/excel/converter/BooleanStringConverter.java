package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

/**
 * @Description: 布尔值与字符串互转转换器，支持自定义 true/false 对应的显示文本。
 * <p>导入时：将 Excel 中的文本（如"是"/"否"）转为 Boolean</p>
 * <p>导出时：将 Boolean 转为指定文本写入 Excel</p>
 * <pre>{@code
 * // 使用示例：默认 "是"/"否"
 * @ExcelProperty(value = "状态", converter = BooleanStringConverter.YesNo.class)
 * private Boolean active;
 *
 * // 使用 "Y"/"N"
 * @ExcelProperty(value = "是否有效", converter = BooleanStringConverter.YN.class)
 * private Boolean valid;
 *
 * // 使用 "True"/"False"
 * @ExcelProperty(value = "结果", converter = BooleanStringConverter.TrueFalse.class)
 * private Boolean result;
 * }</pre>
 */
public class BooleanStringConverter implements Converter<Boolean> {

    private final String trueText;
    private final String falseText;

    public BooleanStringConverter() {
        this("是", "否");
    }

    public BooleanStringConverter(String trueText, String falseText) {
        this.trueText = trueText;
        this.falseText = falseText;
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return Boolean.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Boolean convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                     GlobalConfiguration globalConfiguration) {
        String value = cellData.getStringValue();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        // 支持多种常见 true 表示
        if (trueText.equalsIgnoreCase(trimmed) || "true".equalsIgnoreCase(trimmed)
                || "yes".equalsIgnoreCase(trimmed) || "y".equalsIgnoreCase(trimmed)
                || "1".equals(trimmed)) {
            return Boolean.TRUE;
        }
        // 支持多种常见 false 表示
        if (falseText.equalsIgnoreCase(trimmed) || "false".equalsIgnoreCase(trimmed)
                || "no".equalsIgnoreCase(trimmed) || "n".equalsIgnoreCase(trimmed)
                || "0".equals(trimmed)) {
            return Boolean.FALSE;
        }
        throw new IllegalArgumentException("无法将 '" + value + "' 转换为布尔值，期望值为: " + trueText + "/" + falseText);
    }

    @Override
    public WriteCellData<?> convertToExcelData(Boolean value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        return new WriteCellData<>(value ? trueText : falseText);
    }

    /**
     * "是"/"否" 转换器
     */
    public static class YesNo extends BooleanStringConverter {
        public YesNo() {
            super("是", "否");
        }
    }

    /**
     * "Y"/"N" 转换器
     */
    public static class YN extends BooleanStringConverter {
        public YN() {
            super("Y", "N");
        }
    }

    /**
     * "True"/"False" 转换器
     */
    public static class TrueFalse extends BooleanStringConverter {
        public TrueFalse() {
            super("True", "False");
        }
    }

    /**
     * "1"/"0" 转换器
     */
    public static class OneZero extends BooleanStringConverter {
        public OneZero() {
            super("1", "0");
        }
    }
}
