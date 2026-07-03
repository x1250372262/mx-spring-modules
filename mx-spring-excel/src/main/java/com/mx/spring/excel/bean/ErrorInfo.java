package com.mx.spring.excel.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 错误信息bean
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorInfo {
    private Integer row;
    private Integer cell;
    private String title;
    private String content;
}
