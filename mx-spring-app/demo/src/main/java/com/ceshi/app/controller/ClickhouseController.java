package com.ceshi.app.controller;

import cn.hutool.core.util.IdUtil;
import com.ceshi.app.mapper.IStationCmdRecordMapper;
import com.ceshi.app.model.StationCmdRecord;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.annotation.NoLogin;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/clickhouse")
@NoLogin
@RequiredArgsConstructor
public class ClickhouseController {

    private final IStationCmdRecordMapper iStationCmdRecordMapper;

    @GetMapping("/add")
    public MxResult test() {
        StationCmdRecord stationCmdRecord = StationCmdRecord.builder()
        		.id(IdUtil.fastSimpleUUID())
        		.stationId(IdUtil.fastSimpleUUID())
        		.companyId(IdUtil.fastSimpleUUID())
        		.workshopId(IdUtil.fastSimpleUUID())
        		.controId(IdUtil.fastSimpleUUID())
        		.type("1")
        		.time("2026-08-06")
        		.direction(0)
        		.payload("ceshi")
        		.createTime(System.currentTimeMillis())
        		.lastModifyTime(System.currentTimeMillis())
        		.ackTime(System.currentTimeMillis())
        		.build();
        iStationCmdRecordMapper.insert(stationCmdRecord);
        return MxResult.ok();
    }

    @GetMapping("/list")
    public MxResult test1() {
        return MxResult.okData(iStationCmdRecordMapper.selectList());
    }


}
