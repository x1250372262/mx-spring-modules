package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;

/**
 * @Description: 枚举与字符串互转转换器。
 * <p>导入时：将 Excel 中的文本匹配为对应的枚举值（支持 name 和 ordinal）</p>
 * <p>导出时：将枚举的 name 写入 Excel</p>
 * <pre>{@code
 * // 使用示例
 * @ExcelProperty(value = "状态", converter = EnumStringConverter.class)
 * private UserStatus status;  // "ACTIVE" ↔ UserStatus.ACTIVE
 * }</pre>
 */
public class EnumStringConverter implements Converter<Enum<?>> {

    @Override
    public Class<?> supportJavaTypeKey() {
        return Enum.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Enum<?> convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                     GlobalConfiguration globalConfiguration) {
        String value = cellData.getStringValue();
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        if (contentProperty == null || contentProperty.getField() == null) {
            throw new IllegalArgumentException("使用 EnumStringConverter 必须指定字段类型");
        }
        Class<?> fieldType = contentProperty.getField().getType();
        if (!fieldType.isEnum()) {
            throw new IllegalArgumentException("字段类型不是枚举: " + fieldType.getName());
        }
        String trimmed = value.trim();
        @SuppressWarnings({"unchecked", "rawtypes"})
        Enum<?>[] constants = ((Class<Enum>) fieldType).getEnumConstants();
        for (Enum<?> e : constants) {
            if (e.name().equalsIgnoreCase(trimmed) || String.valueOf(e.ordinal()).equals(trimmed)) {
                return e;
            }
        }
        throw new IllegalArgumentException("无法将 '" + value + "' 转换为 " + fieldType.getSimpleName() + " 枚举值");
    }

    @Override
    public WriteCellData<?> convertToExcelData(Enum<?> value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        return new WriteCellData<>(value == null ? "" : value.name());
    }
}
