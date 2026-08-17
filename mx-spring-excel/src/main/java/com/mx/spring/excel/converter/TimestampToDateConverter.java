package com.mx.spring.excel.converter;

import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.enums.CellDataTypeEnum;
import org.apache.fesod.sheet.metadata.GlobalConfiguration;
import org.apache.fesod.sheet.metadata.data.ReadCellData;
import org.apache.fesod.sheet.metadata.data.WriteCellData;
import org.apache.fesod.sheet.metadata.property.ExcelContentProperty;
import org.apache.fesod.sheet.util.DateUtils;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Date;

/**
 * @author mengxiang
 * @Description: 通用日期 ↔ Date 转换器，自动识别 Excel 中的各种日期格式。
 * <p>导入时自动识别以下 Excel 格式：</p>
 * <ul>
 *   <li>Excel 日期类型（DATE）→ 直接转为 Date</li>
 *   <li>Excel 数字类型（NUMBER）→ 判断是时间戳毫秒值还是 Excel 序列日期，自动转换</li>
 *   <li>Excel 字符串类型（STRING）→ 解析日期文本（支持多种常见格式）</li>
 * </ul>
 * <p>导出时：将 Date 写为 Excel 日期类型</p>
 */
public class TimestampToDateConverter implements Converter<Date> {

    /**
     * 时间戳阈值：大于此值的数字视为毫秒时间戳，否则视为 Excel 序列日期
     * 约 2001-09-09 之后的毫秒时间戳都大于此值
     */
    private static final long TIMESTAMP_THRESHOLD = 1_000_000_000_000L;

    @Override
    public Class<?> supportJavaTypeKey() {
        return Date.class;
    }

    @Override
    public CellDataTypeEnum supportExcelTypeKey() {
        return CellDataTypeEnum.STRING;
    }

    @Override
    public Date convertToJavaData(ReadCellData<?> cellData, ExcelContentProperty contentProperty,
                                  GlobalConfiguration globalConfiguration) {
        return DateConvertHelper.readAsDate(cellData, globalConfiguration);
    }

    private static final DateTimeFormatter EXPORT_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.systemDefault());

    @Override
    public WriteCellData<?> convertToExcelData(Date value, ExcelContentProperty contentProperty,
                                               GlobalConfiguration globalConfiguration) {
        if (value == null) {
            return new WriteCellData<>("");
        }
        // 写为格式化字符串，避免 Excel 显示为序列号
        return new WriteCellData<>(EXPORT_FORMATTER.format(value.toInstant()));
    }

    /**
     * 日期转换工具方法，供其他转换器复用
     */
    static class DateConvertHelper {

        static final long TIMESTAMP_THRESHOLD = 1_000_000_000_000L;
        static final String[] COMMON_PATTERNS = {
                "yyyy-MM-dd HH:mm:ss",
                "yyyy-MM-dd",
                "yyyy/MM/dd HH:mm:ss",
                "yyyy/MM/dd",
                "yyyy年MM月dd日 HH:mm:ss",
                "yyyy年MM月dd日",
                "MM/dd/yyyy HH:mm:ss",
                "MM/dd/yyyy",
                "dd/MM/yyyy HH:mm:ss",
                "dd/MM/yyyy"
        };

        /**
         * 从 ReadCellData 中读取日期，自动识别 NUMBER/STRING/DATE 类型
         */
        static Date readAsDate(ReadCellData<?> cellData, GlobalConfiguration globalConfiguration) {
            CellDataTypeEnum type = cellData.getType();
            if (type == null) {
                return null;
            }
            return switch (type) {
                case DATE, NUMBER -> readNumberAsDate(cellData, globalConfiguration);
                case STRING, DIRECT_STRING, RICH_TEXT_STRING -> readStringAsDate(cellData);
                default -> null;
            };
        }

        /**
         * 数字类型转 Date：自动判断是时间戳还是 Excel 序列日期
         */
        static Date readNumberAsDate(ReadCellData<?> cellData, GlobalConfiguration globalConfiguration) {
            BigDecimal numberValue = cellData.getNumberValue();
            if (numberValue == null) {
                return null;
            }
            double doubleValue = numberValue.doubleValue();
            long longValue = numberValue.longValue();

            // 大数字 → 毫秒时间戳
            if (longValue >= TIMESTAMP_THRESHOLD) {
                return new Date(longValue);
            }
            // 小数字 → Excel 序列日期
            boolean use1904 = globalConfiguration != null && Boolean.TRUE.equals(globalConfiguration.getUse1904windowing());
            return DateUtils.getJavaDate(doubleValue, use1904);
        }

        /**
         * 字符串类型转 Date：尝试多种常见格式
         */
        static Date readStringAsDate(ReadCellData<?> cellData) {
            String str = cellData.getStringValue();
            if (str == null || str.trim().isEmpty()) {
                return null;
            }
            str = str.trim();

            // 先尝试是否为纯数字（时间戳字符串）
            try {
                long ts = Long.parseLong(str);
                if (ts >= TIMESTAMP_THRESHOLD) {
                    return new Date(ts);
                }
            } catch (NumberFormatException ignored) {
                // 不是纯数字，继续尝试日期格式
            }

            // 尝试常见日期格式
            for (String pattern : COMMON_PATTERNS) {
                try {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern(pattern);
                    // 尝试 LocalDateTime
                    LocalDateTime ldt = LocalDateTime.parse(str, formatter);
                    return Date.from(ldt.atZone(ZoneId.systemDefault()).toInstant());
                } catch (DateTimeParseException ignored) {
                    // 继续尝试下一个格式
                }
            }

            throw new IllegalArgumentException("无法将 '" + str + "' 解析为日期，支持的格式: " + String.join(", ", COMMON_PATTERNS));
        }

        /**
         * 从 ReadCellData 中读取时间戳（毫秒），自动识别各种类型
         */
        static long readAsTimestamp(ReadCellData<?> cellData, GlobalConfiguration globalConfiguration) {
            CellDataTypeEnum type = cellData.getType();
            if (type == null) {
                throw new IllegalArgumentException("单元格类型为空");
            }
            switch (type) {
                case NUMBER:
                    BigDecimal numberValue = cellData.getNumberValue();
                    if (numberValue == null) {
                        throw new IllegalArgumentException("单元格数字值为空");
                    }
                    long longVal = numberValue.longValue();
                    if (longVal >= TIMESTAMP_THRESHOLD) {
                        return longVal;
                    }
                    // Excel 序列日期 → 转为 Date → 转为时间戳
                    boolean use1904 = globalConfiguration != null && Boolean.TRUE.equals(globalConfiguration.getUse1904windowing());
                    Date date = DateUtils.getJavaDate(numberValue.doubleValue(), use1904);
                    return date.getTime();

                case DATE:
                    boolean use1904d = globalConfiguration != null && Boolean.TRUE.equals(globalConfiguration.getUse1904windowing());
                    Date dateVal = DateUtils.getJavaDate(cellData.getNumberValue().doubleValue(), use1904d);
                    return dateVal.getTime();

                case STRING:
                case DIRECT_STRING:
                case RICH_TEXT_STRING:
                    String str = cellData.getStringValue();
                    if (str == null || str.trim().isEmpty()) {
                        throw new IllegalArgumentException("单元格字符串值为空");
                    }
                    str = str.trim();
                    // 尝试纯数字
                    try {
                        return Long.parseLong(str);
                    } catch (NumberFormatException ignored) {
                        // 继续尝试日期格式
                    }
                    // 尝试日期格式
                    Date parsedDate = readStringAsDate(cellData);
                    if (parsedDate != null) {
                        return parsedDate.getTime();
                    }

                default:
                    throw new IllegalArgumentException("不支持的单元格类型: " + type);
            }
        }

        /**
         * 从 ReadCellData 中读取格式化日期字符串，自动识别各种类型
         */
        static String readAsFormattedString(ReadCellData<?> cellData, GlobalConfiguration globalConfiguration,
                                            DateTimeFormatter formatter) {
            CellDataTypeEnum type = cellData.getType();
            if (type == null) {
                return null;
            }
            switch (type) {
                case DATE:
                case NUMBER:
                    Date date = readNumberAsDate(cellData, globalConfiguration);
                    if (date == null) {
                        return null;
                    }
                    return formatter.format(date.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());

                case STRING:
                case DIRECT_STRING:
                case RICH_TEXT_STRING:
                    String str = cellData.getStringValue();
                    if (str == null || str.trim().isEmpty()) {
                        return null;
                    }
                    // 先解析为 Date，再格式化输出（统一格式）
                    Date parsedDate = readStringAsDate(cellData);
                    if (parsedDate != null) {
                        return formatter.format(parsedDate.toInstant().atZone(ZoneId.systemDefault()).toLocalDateTime());
                    }

                default:
                    return cellData.getStringValue();
            }
        }
    }
}
