package com.ceshi.app.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OrderVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String productName;

    private Long price;

    private Integer num;

    private Long totalPrice;

    private Long createTime;
}
