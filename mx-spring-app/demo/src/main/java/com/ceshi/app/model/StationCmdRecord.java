package com.ceshi.app.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serial;
import java.io.Serializable;

/**
* station_cmd_record
*
* @author mx-maven-plugin
* @date 2026/08/06
*/
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = StationCmdRecord.TABLE_NAME, keepGlobalPrefix = true)
public class StationCmdRecord implements Serializable {

@Serial
private static final long serialVersionUID = 1L;

public static final String TABLE_NAME = "station_cmd_record";

    /**  */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /**  */
    @TableField(value = Fields.STATION_ID)
    private java.lang.String stationId;

    /**  */
    @TableField(value = Fields.COMPANY_ID)
    private java.lang.String companyId;

    /**  */
    @TableField(value = Fields.WORKSHOP_ID)
    private java.lang.String workshopId;

    /**  */
    @TableField(value = Fields.CONTRO_ID)
    private java.lang.String controId;

    /**  */
    @TableField(value = Fields.TYPE)
    private java.lang.String type;

    /**  */
    @TableField(value = Fields.TIME)
    private java.lang.String time;

    /**  */
    @TableField(value = Fields.DIRECTION)
    private java.lang.Integer direction;

    /**  */
    @TableField(value = Fields.PAYLOAD)
    private java.lang.String payload;

    /**  */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**  */
    @TableField(value = Fields.LAST_MODIFY_TIME)
    private java.lang.Long lastModifyTime;

    /**  */
    @TableField(value = Fields.ACK_TIME)
    private java.lang.Long ackTime;


    public static class Fields {
        public static final String ID = "id";
        public static final String STATION_ID = "station_id";
        public static final String COMPANY_ID = "company_id";
        public static final String WORKSHOP_ID = "workshop_id";
        public static final String CONTRO_ID = "contro_id";
        public static final String TYPE = "type";
        public static final String TIME = "time";
        public static final String DIRECTION = "direction";
        public static final String PAYLOAD = "payload";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
        public static final String ACK_TIME = "ack_time";
    }

}
