package com.ceshi.app.controller;

import cn.hutool.core.util.IdUtil;
import com.ceshi.app.model.Product;
import com.ceshi.app.model.StationCmdRecord;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.queue.GenericBatcher;
import com.mx.spring.dev.support.queue.QueueMessage;
import com.mx.spring.security.base.annotation.NoLogin;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@Slf4j
@MxRestController
@RequestMapping("/queue")
@NoLogin
public class QueueController {

    private final GenericBatcher<QueueMessage<?>> mysqlBatcher;
    private final GenericBatcher<QueueMessage<?>> ckBatcher;

    public QueueController(
            @Qualifier("mysqlBatcher") GenericBatcher<QueueMessage<?>> mysqlBatcher,
            @Qualifier("ckBatcher") GenericBatcher<QueueMessage<?>> ckBatcher) {
        this.mysqlBatcher = mysqlBatcher;
        this.ckBatcher = ckBatcher;
    }

    @GetMapping("/test/{type}")
    public MxResult test(@PathVariable String type) {
        long time = System.currentTimeMillis();
        if ("ck".equals(type)) {
            for (int i = 1; i <= 10; i++) {
                StationCmdRecord stationCmdRecord = StationCmdRecord.builder()
                        .id(IdUtil.fastSimpleUUID())
                        .stationId(IdUtil.fastSimpleUUID())
                        .companyId(IdUtil.fastSimpleUUID())
                        .workshopId(IdUtil.fastSimpleUUID())
                        .controId(IdUtil.fastSimpleUUID())
                        .type("on")
                        .time("2026-08-17")
                        .direction(0)
                        .payload(i + "")
                        .createTime(time)
                        .lastModifyTime(time)
                        .ackTime(time)
                        .build();
                ckBatcher.offer(QueueMessage.insert("stationCmdRecord",stationCmdRecord));
            }
        } else {
            for (int i = 1; i <= 10; i++) {
                Product product = Product.builder()
                        .id(IdUtil.fastSimpleUUID())
                        .name("product" + i)
                        .createTime(time)
                        .build();
                mysqlBatcher.offer(QueueMessage.insert("product",product));
            }
        }

        return MxResult.ok();
    }


}
