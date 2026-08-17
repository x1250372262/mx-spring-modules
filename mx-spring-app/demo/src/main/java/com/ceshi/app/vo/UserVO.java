package com.ceshi.app.vo;

import com.mx.spring.excel.converter.DateToTimestampConverter;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.annotation.ExcelProperty;
import org.apache.fesod.sheet.annotation.format.DateTimeFormat;

/**
 * @Author: xujianpeng.
 * @Date 2026/8/17.
 * @Time: 10:58.
 * @Description:
 */
@Data
@Slf4j
public class UserVO {

    @ExcelProperty(index = 0)
    private Integer seq;
    @ExcelProperty(index = 1)
    private String name;
    @ExcelProperty(index = 2)
    private Integer age;
    @ExcelProperty(index = 3)
    private Double score;
    @ExcelProperty(index = 4, converter = DateToTimestampConverter.class)
    private Long time;
}
