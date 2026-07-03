package com.mx.spring.security.base.model;

import com.baomidou.mybatisplus.annotation.*;
import lombok.*;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

/**
 * sft_security_user_role
 *
 * @author mx-maven-plugin
 * @date 2026/06/25
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(SecurityUserRole.TABLE_NAME)
public class SecurityUserRole implements Serializable {

    public static final String TABLE_NAME = "sft_security_user_role";

    /** id */
    @TableId(value = Fields.ID, type = IdType.INPUT)
    private java.lang.String id;

    /** 客户端 */
    @TableField(value = Fields.CLIENT)
    private java.lang.String client;

    /** 管理员id */
    @TableField(value = Fields.USER_ID)
    private java.lang.String userId;

    /** 角色id */
    @TableField(value = Fields.ROLE_ID)
    private java.lang.String roleId;

    /** 创建人 */
    @TableField(value = Fields.CREATE_USER)
    private java.lang.String createUser;

    /** 创建时间 */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /** 最后更新人 */
    @TableField(value = Fields.LAST_MODIFY_USER)
    private java.lang.String lastModifyUser;

    /** 最后更新时间 */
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
