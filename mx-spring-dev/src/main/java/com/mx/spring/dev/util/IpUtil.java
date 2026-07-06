package com.mx.spring.dev.util;

import java.util.regex.Pattern;

/**
 * IP 工具类，支持 IPv4 / IPv6
 *
 * @Author: mengxiang.
 * @Date 2026/07/03.
 */
public class IpUtil {

    private static final Pattern IPV4_PATTERN =
            Pattern.compile("^(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})\\.(\\d{1,3})$");


    public static boolean isIPv4(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        var m = IPV4_PATTERN.matcher(ip.trim());
        if (!m.matches()) {
            return false;
        }
        for (int i = 1; i <= 4; i++) {
            int num = Integer.parseInt(m.group(i));
            if (num < 0 || num > 255) {
                return false;
            }
        }
        return true;
    }

    /**
     * 简单判断 IPv6（包含 ":" 且不是纯 IPv4）
     */
    public static boolean isIPv6(String ip) {
        if (ip == null || ip.isEmpty()) {
            return false;
        }
        ip = ip.trim();
        int idx = ip.indexOf('%');
        if (idx > 0) {
            ip = ip.substring(0, idx);
        }
        return ip.contains(":") && !isIPv4(ip);
    }
}
