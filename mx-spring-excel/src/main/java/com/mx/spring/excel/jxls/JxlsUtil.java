package com.mx.spring.excel.jxls;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.Date;
import java.util.StringJoiner;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Jxls 模板默认工具类，在模板中通过 {@code funcs:xxx(...)} 调用。
 * <pre>{@code
 * // 模板中使用示例：
 * ${funcs:formatDate(createTime, "yyyy-MM-dd")}
 * ${funcs:formatNow("yyyy-MM-dd HH:mm")}
 * ${funcs:formatNumber(amount, "#,##0.00")}
 * ${funcs:iif(status == 1, "启用", "禁用")}
 * ${funcs:toChineseAmount(total)}
 * }</pre>
 */
public class JxlsUtil {

    // ==================== 日期格式化 ====================

    /**
     * 格式化 {@link Date}，返回格式化后的字符串
     */
    public String formatDate(Date date, String pattern) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat(pattern).format(date);
    }

    /**
     * 格式化 {@link LocalDateTime}
     */
    public String formatDate(LocalDateTime date, String pattern) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 格式化 {@link LocalDate}
     */
    public String formatDate(LocalDate date, String pattern) {
        if (date == null) {
            return "";
        }
        return date.format(DateTimeFormatter.ofPattern(pattern));
    }

    /**
     * 当前日期时间，按指定格式输出
     */
    public String formatNow(String pattern) {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern(pattern));
    }

    // ==================== 数值格式化 ====================

    /**
     * 格式化数字，如 {@code formatNumber(1234.5, "#,##0.00")} → "1,234.50"
     */
    public String formatNumber(Number num, String pattern) {
        if (num == null) {
            return "";
        }
        return new DecimalFormat(pattern).format(num);
    }

    /**
     * 保留 n 位小数，四舍五入
     */
    public String round(Number num, int scale) {
        if (num == null) {
            return "";
        }
        BigDecimal bd = new BigDecimal(num.toString()).setScale(scale, RoundingMode.HALF_UP);
        return bd.stripTrailingZeros().toPlainString();
    }

    // ==================== 逻辑判断 ====================

    /**
     * 三元表达式：condition 为 true 返回 trueVal，否则返回 falseVal
     */
    public Object iif(boolean condition, Object trueVal, Object falseVal) {
        return condition ? trueVal : falseVal;
    }

    // ==================== 空值与字符串 ====================

    /**
     * 值为 null 时返回默认值
     */
    public Object defaultIfNull(Object obj, Object defaultVal) {
        return obj != null ? obj : defaultVal;
    }

    /**
     * 字符串为空（null 或空串）时返回默认值
     */
    public String defaultIfBlank(String str, String defaultVal) {
        return str != null && !str.isEmpty() ? str : defaultVal;
    }

    /**
     * 拼接集合元素
     */
    public String join(Collection<?> coll, String separator) {
        if (coll == null || coll.isEmpty()) {
            return "";
        }
        StringJoiner sj = new StringJoiner(separator);
        for (Object item : coll) {
            sj.add(item != null ? item.toString() : "");
        }
        return sj.toString();
    }

    // ==================== 数据转换 ====================

    /**
     * 数字转中文大写金额
     */
    public String toChineseAmount(Number num) {
        if (num == null) {
            return "";
        }
        return NumberToChinese.toChineseAmount(num.doubleValue());
    }

    // ──────────────────────────────────────────────
    // 数字转中文大写（内部实现）
    // ──────────────────────────────────────────────
    private static class NumberToChinese {
        private static final String[] CN_UPPER_NUM = {"零", "壹", "贰", "叁", "肆", "伍", "陆", "柒", "捌", "玖"};
        private static final String[] CN_UPPER_UNIT = {"", "拾", "佰", "仟"};
        private static final String[] CN_UPPER_SECTION = {"", "万", "亿", "万亿"};

        static String toChineseAmount(double amount) {
            if (amount == 0) {
                return "零元整";
            }
            if (amount < 0) {
                return "负" + toChineseAmount(-amount);
            }
            long yuan = (long) amount;
            int jiao = (int) Math.round((amount - yuan) * 100);
            StringBuilder sb = new StringBuilder();
            appendInteger(sb, yuan);
            sb.append("元");
            if (jiao == 0) {
                sb.append("整");
            } else {
                int j = jiao / 10;
                int f = jiao % 10;
                if (j > 0) {
                    sb.append(CN_UPPER_NUM[j]).append("角");
                }
                if (f > 0) {
                    sb.append(CN_UPPER_NUM[f]).append("分");
                }
            }
            return sb.toString();
        }

        private static void appendInteger(StringBuilder sb, long num) {
            if (num == 0) {
                sb.insert(0, "零");
                return;
            }
            int secIdx = 0;
            while (num > 0) {
                String sec = sectionToChinese((int) (num % 10000), secIdx == 0);
                if (secIdx > 0 && !sec.isEmpty()) sec += CN_UPPER_SECTION[secIdx];
                sb.insert(0, sec);
                num /= 10000;
                secIdx++;
            }
        }

        private static String sectionToChinese(int num, boolean isLast) {
            if (num == 0) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            boolean hasZero = false;
            for (int i = 0; i < 4 && num > 0; i++) {
                int d = num % 10;
                if (d == 0) {
                    hasZero = true;
                } else {
                    if (hasZero && !sb.isEmpty()) {
                        sb.insert(0, "零");
                    }
                    sb.insert(0, CN_UPPER_UNIT[i]);
                    sb.insert(0, CN_UPPER_NUM[d]);
                    hasZero = false;
                }
                num /= 10;
            }
            return sb.toString();
        }
    }
}
