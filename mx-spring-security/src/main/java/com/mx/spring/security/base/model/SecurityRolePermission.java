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
 * security_role_permission
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityRolePermission.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityRolePermission implements Serializable {

    public static final String TABLE_NAME = "security_role_permission";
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
     * 角色id
     */
    @TableField(value = Fields.ROLE_ID)
    private java.lang.String roleId;

    /**
     * 权限id
     */
    @TableField(value = Fields.PERMISSON_ID)
    private java.lang.String permissonId;

    /**
     * 创建时间
     */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**
     * 权限组名称
     */
    @TableField(value = Fields.GROUP_NAME)
    private java.lang.String groupName;

    /**
     * 权限名称
     */
    @TableField(value = Fields.PERMISSION_NAME)
    private java.lang.String permissionName;

    /**
     * 权限码
     */
    @TableField(value = Fields.PERMISSION_CODE)
    private java.lang.String permissionCode;


    public static class Fields {
        public static final String ID = "id";
        public static final String CLIENT = "client";
        public static final String ROLE_ID = "role_id";
        public static final String PERMISSON_ID = "permisson_id";
        public static final String CREATE_TIME = "create_time";
        public static final String GROUP_NAME = "group_name";
        public static final String PERMISSION_NAME = "permission_name";
        public static final String PERMISSION_CODE = "permission_code";
    }

}
