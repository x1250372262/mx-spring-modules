package com.ceshi.app.vo;

import com.mx.spring.excel.converter.DateToTimestampConverter;
import com.mx.spring.excel.converter.TimestampToDateConverter;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.annotation.ExcelProperty;

import java.io.Serial;
import java.io.Serializable;

/**
 * product
 *
 * @author mx-maven-plugin
 * @date 2026/08/06
 */
@Data
@Slf4j
public class ProductVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @ExcelProperty(value = "id")
    private String id;
    @ExcelProperty(value = "产品名称")
    private String name;
    @ExcelProperty(value = "创建时间",converter = DateToTimestampConverter.class)
    private Long createTime;


}
