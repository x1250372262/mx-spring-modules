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
 * @Description: 小数精度转换器，支持 Double/BigDecimal 在导入导出时自动四舍五入到指定小数位数。
 * <p>导入时：将 Excel 中的数字四舍五入到指定精度</p>
 * <p>导出时：将 Java 中的数字四舍五入到指定精度后写入 Excel</p>
 * <pre>{@code
 * // 使用示例：保留2位小数
 * @ExcelProperty(value = "金额", converter = DecimalScaleConverter.Scale2.class)
 * private Double amount;
 *
 * // 保留4位小数
 * @ExcelProperty(value = "汇率", converter = DecimalScaleConverter.Scale4.class)
 * private BigDecimal rate;
 * }</pre>
 */
public class DecimalScaleConverter implements Converter<Number> {

    private final int scale;
    private final RoundingMode roundingMode;

    public DecimalScaleConverter() {
        this(2, RoundingMode.HALF_UP);
    }

    public DecimalScaleConverter(int scale) {
        this(scale, RoundingMode.HALF_UP);
    }

    public DecimalScaleConverter(int scale, RoundingMode roundingMode) {
        this.scale = scale;
        this.roundingMode = roundingMode;
    }

    @Override
    public Class<?> supportJavaTypeKey() {
        return Number.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.NUMBER;
    }

    @Override
    public Number convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                    GlobalConfiguration globalConfiguration) {
        return cellData.getNumberValue().setScale(scale, roundingMode);
    }

    @Override
    public WriteCellData<?> convertToExcelData(Number value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        BigDecimal bd = value instanceof BigDecimal ? (BigDecimal) value : BigDecimal.valueOf(value.doubleValue());
        return new WriteCellData<>(bd.setScale(scale, roundingMode));
    }

    /**
     * 保留0位小数（整数）
     */
    public static class Scale0 extends DecimalScaleConverter {
        public Scale0() {
            super(0);
        }
    }

    /**
     * 保留1位小数
     */
    public static class Scale1 extends DecimalScaleConverter {
        public Scale1() {
            super(1);
        }
    }

    /**
     * 保留2位小数
     */
    public static class Scale2 extends DecimalScaleConverter {
        public Scale2() {
            super(2);
        }
    }

    /**
     * 保留3位小数
     */
    public static class Scale3 extends DecimalScaleConverter {
        public Scale3() {
            super(3);
        }
    }

    /**
     * 保留4位小数
     */
    public static class Scale4 extends DecimalScaleConverter {
        public Scale4() {
            super(4);
        }
    }

    /**
     * 保留6位小数
     */
    public static class Scale6 extends DecimalScaleConverter {
        public Scale6() {
            super(6);
        }
    }
}
