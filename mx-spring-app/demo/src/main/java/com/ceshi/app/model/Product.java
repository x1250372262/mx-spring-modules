package com.ceshi.app.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * mx_product
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = Product.TABLE_NAME, keepGlobalPrefix = true)
public class Product implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "product";

    /**  */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /** 名称 */
    @TableField(value = Fields.NAME)
    private java.lang.String name;

    /** 创建时间 */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;


    public static class Fields {
        public static final String ID = "id";
        public static final String NAME = "name";
        public static final String CREATE_TIME = "create_time";
    }

}
