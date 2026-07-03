package com.mx.spring.netty.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 地址bean
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RemoteAddress {

    private String host;

    private int port;

}
