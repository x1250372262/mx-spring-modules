package com.mx.spring.excel.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 结果bean
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ResultBean<T> {
    private List<T> resultData;
    private List<ErrorInfo> errorInfoList;
}
