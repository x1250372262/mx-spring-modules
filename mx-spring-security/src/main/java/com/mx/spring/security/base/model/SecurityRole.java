package com.mx.spring.security.base.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * security_role
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityRole.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityRole implements Serializable {

    public static final String TABLE_NAME = "security_role";
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /**
     * 资源id 默认和客户端一致
     */
    @TableField(value = Fields.RESOURCE_ID)
    private java.lang.String resourceId;

    /**
     * 客户端
     */
    @TableField(value = Fields.CLIENT)
    private java.lang.String client;

    /**
     * 名称
     */
    @TableField(value = Fields.NAME)
    private java.lang.String name;

    /**
     * 备注
     */
    @TableField(value = Fields.REMARK)
    private java.lang.String remark;

    /**
     * 创建人
     */
    @TableField(value = Fields.CREATE_USER)
    private java.lang.String createUser;

    /**
     * 创建时间
     */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**
     * 最后更新人
     */
    @TableField(value = Fields.LAST_MODIFY_USER)
    private java.lang.String lastModifyUser;

    /**
     * 最后更新时间
     */
    @TableField(value = Fields.LAST_MODIFY_TIME)
    private java.lang.Long lastModifyTime;


    public static class Fields {
        public static final String ID = "id";
        public static final String RESOURCE_ID = "resource_id";
        public static final String CLIENT = "client";
        public static final String NAME = "name";
        public static final String REMARK = "remark";
        public static final String CREATE_USER = "create_user";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_USER = "last_modify_user";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
    }

}
