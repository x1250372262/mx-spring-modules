package com.mx.maven.util;

import org.fusesource.jansi.Ansi;

import static org.fusesource.jansi.Ansi.ansi;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
public class PrintUtil {

    public static void out(Ansi.Color color, String msg) {
        System.out.println(ansi().fg(color).a(msg).reset());
    }
}
