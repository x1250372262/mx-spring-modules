package com.ceshi.app.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
 * mx_order
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value= Order.TABLE_NAME, keepGlobalPrefix = true)
public class Order implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    public static final String TABLE_NAME = "order";

    /**  */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /** 产品id */
    @TableField(value = Fields.PRODUCT_ID)
    private java.lang.String productId;

    /** 单价 */
    @TableField(value = Fields.PRICE)
    private java.lang.Long price;

    /** 数量 */
    @TableField(value = Fields.NUM)
    private java.lang.Integer num;

    /** 总价 */
    @TableField(value = Fields.TOTAL_PRICE)
    private java.lang.Long totalPrice;

    /** 创建时间 */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;


    public static class Fields {
        public static final String ID = "id";
        public static final String PRODUCT_ID = "product_id";
        public static final String PRICE = "price";
        public static final String NUM = "num";
        public static final String TOTAL_PRICE = "total_price";
        public static final String CREATE_TIME = "create_time";
    }

}
