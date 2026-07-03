package com.mx.maven.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: mengxiang.
 * @create: 2021-09-30 09:21
 * @Description: 属性对象
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Attr {

    String varType;
    String varName;
    String columnName;
    String columnType;
    String comment;
    boolean nullable;
}
