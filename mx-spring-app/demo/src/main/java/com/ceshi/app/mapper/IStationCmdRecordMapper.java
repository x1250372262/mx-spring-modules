package com.ceshi.app.mapper;

import com.ceshi.app.model.StationCmdRecord;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.jdbc.clickhouse.annotation.ClickHouse;
import org.apache.ibatis.annotations.Mapper;

/**
* StationCmdRecord Mapper
*
* @author mx-maven-plugin
* @date 2026/08/06
*/
@Mapper
@ClickHouse
public interface IStationCmdRecordMapper extends MxBaseMapper<StationCmdRecord> {

}

