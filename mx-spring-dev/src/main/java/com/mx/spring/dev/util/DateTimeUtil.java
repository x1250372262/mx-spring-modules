package com.mx.spring.dev.util;

import org.apache.commons.lang3.StringUtils;

import java.util.Date;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 日期工具类
 */
public class DateTimeUtil {

    public static final long SECOND = 1000L;

    public static final long MINUTE = SECOND * 60;

    public static final long HOUR = MINUTE * 60;

    public static final long DAY = HOUR * 24;

    public static final long WEEK = DAY * 7;

    public static final String YYYY_MM_DD_HH_MM_SS_SSS = "yyyy-MM-dd HH:mm:ss.SSS";

    public static final String YYYY_MM_DD_HH_MM_SS = "yyyy-MM-dd HH:mm:ss";

    public static final String YYYY_MM_DD = "yyyy-MM-dd";

    public static final String YYYY_MM = "yyyy-MM";

    public static final String YYYY = "yyyy";

    public static final String YYYY_MM_DD_HH_MM = "yyyy-MM-dd HH:mm";

    private DateTimeUtil() {

    }


    public static String formatTime(long time, String format) {
        return cn.hutool.core.date.DateUtil.format(new Date(time), StringUtils.defaultIfBlank(format, YYYY_MM_DD_HH_MM_SS));
    }

    public static String formatTime(long time) {
        return formatTime(time, null);
    }

}
