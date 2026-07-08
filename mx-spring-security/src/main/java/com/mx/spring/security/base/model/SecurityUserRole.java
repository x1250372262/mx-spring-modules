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
 * security_user_role
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityUserRole.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityUserRole implements Serializable {

    public static final String TABLE_NAME = "security_user_role";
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
     * 管理员id
     */
    @TableField(value = Fields.USER_ID)
    private java.lang.String userId;

    /**
     * 角色id
     */
    @TableField(value = Fields.ROLE_ID)
    private java.lang.String roleId;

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
        public static final String USER_ID = "user_id";
        public static final String ROLE_ID = "role_id";
        public static final String CREATE_USER = "create_user";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_USER = "last_modify_user";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
    }

}
