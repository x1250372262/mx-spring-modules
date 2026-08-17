package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @Description: 百分比转换器，支持 Excel 中的百分比文本与 Java 小数互转。
 * <p>导入时：将 Excel 中的百分比文本（如"85%"）转为小数（0.85）</p>
 * <p>导出时：将 Java 小数（0.85）转为百分比文本（"85%"）写入 Excel</p>
 * <pre>{@code
 * // 使用示例
 * @ExcelProperty(value = "完成率", converter = NumberPercentConverter.class)
 * private Double completionRate;  // 0.85 ↔ "85%"
 * }</pre>
 */
public class NumberPercentConverter implements Converter<Number> {

    private final int scale;

    public NumberPercentConverter() {
        this(2);
    }

    public NumberPercentConverter(int scale) {
        this.scale = scale;
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return Number.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Number convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        String value = cellData.getStringValue();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        String trimmed = value.trim();
        // 如果包含%，去掉%并除以100
        if (trimmed.endsWith("%")) {
            String numStr = trimmed.substring(0, trimmed.length() - 1).trim();
            return new BigDecimal(numStr).divide(BigDecimal.valueOf(100), scale + 2, RoundingMode.HALF_UP);
        }
        // 如果不包含%，直接返回数字
        return new BigDecimal(trimmed).setScale(scale, RoundingMode.HALF_UP);
    }

    @Override
    public WriteCellData<?> convertToExcelData(Number value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        BigDecimal bd = value instanceof BigDecimal ? (BigDecimal) value : BigDecimal.valueOf(value.doubleValue());
        // 乘以100并加上%
        BigDecimal percent = bd.multiply(BigDecimal.valueOf(100)).setScale(scale, RoundingMode.HALF_UP);
        return new WriteCellData<>(percent.toPlainString() + "%");
    }

    /**
     * 百分比转换器 - 保留0位小数
     */
    public static class Percent0 extends NumberPercentConverter {
        public Percent0() {
            super(0);
        }
    }

    /**
     * 百分比转换器 - 保留2位小数
     */
    public static class Percent2 extends NumberPercentConverter {
        public Percent2() {
            super(2);
        }
    }
}
