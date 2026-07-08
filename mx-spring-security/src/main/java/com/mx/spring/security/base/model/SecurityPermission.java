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
 * security_permission
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityPermission.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityPermission implements Serializable {

    public static final String TABLE_NAME = "security_permission";
    @Serial
    private static final long serialVersionUID = 1L;
    /**
     * id
     */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /**
     * 客户端
     */
    @TableField(value = Fields.CLIENT)
    private java.lang.String client;

    /**
     * 权限组名称
     */
    @TableField(value = Fields.GROUP_NAME)
    private java.lang.String groupName;

    /**
     * 组名称i18nkey
     */
    @TableField(value = Fields.GROUP_I18N_KEY)
    private java.lang.String groupI18nKey;

    /**
     * 权限名称
     */
    @TableField(value = Fields.PERMISSION_NAME)
    private java.lang.String permissionName;

    /**
     * 权限名i18nkey
     */
    @TableField(value = Fields.PERMISSION_I18N_KEY)
    private java.lang.String permissionI18nKey;

    /**
     * 权限码
     */
    @TableField(value = Fields.PERMISSION_CODE)
    private java.lang.String permissionCode;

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
        public static final String CLIENT = "client";
        public static final String GROUP_NAME = "group_name";
        public static final String GROUP_I18N_KEY = "group_i18n_key";
        public static final String PERMISSION_NAME = "permission_name";
        public static final String PERMISSION_I18N_KEY = "permission_i18n_key";
        public static final String PERMISSION_CODE = "permission_code";
        public static final String CREATE_USER = "create_user";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_USER = "last_modify_user";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
    }

}
