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
 * security_user
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityUser.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityUser implements Serializable {

    public static final String TABLE_NAME = "security_user";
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
     * 用户名
     */
    @TableField(value = Fields.USER_NAME)
    private java.lang.String userName;

    /**
     * 真实姓名
     */
    @TableField(value = Fields.REAL_NAME)
    private java.lang.String realName;

    /**
     * 头像
     */
    @TableField(value = Fields.PHOTO_URI)
    private java.lang.String photoUri;

    /**
     * 密码
     */
    @TableField(value = Fields.PASSWORD)
    private java.lang.String password;

    /**
     * 手机号
     */
    @TableField(value = Fields.MOBILE)
    private java.lang.String mobile;

    /**
     * 性别
     */
    @TableField(value = Fields.GENDER)
    private java.lang.Integer gender;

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
     * 最后修改时间
     */
    @TableField(value = Fields.LAST_MODIFY_TIME)
    private java.lang.Long lastModifyTime;

    /**
     * 最后修改人
     */
    @TableField(value = Fields.LAST_MODIFY_USER)
    private java.lang.String lastModifyUser;

    /**
     * 密码加密字符串
     */
    @TableField(value = Fields.SALT)
    private java.lang.String salt;

    /**
     * 禁用状态
     */
    @TableField(value = Fields.DISABLE_STATUS)
    private java.lang.Integer disableStatus;

    /**
     * 是否是总管理员
     */
    @TableField(value = Fields.FOUNDER)
    private java.lang.Integer founder;

    /**
     * 账号类型 0普通账号 1特殊账号（每个资源id一个，供SSO使用，权限与总管理员一致）
     */
    @TableField(value = Fields.ACCOUNT_TYPE)
    private java.lang.Integer accountType;

    /**
     * 登录错误次数
     */
    @TableField(value = Fields.LOGIN_ERROR_COUNT)
    private java.lang.Integer loginErrorCount;

    /**
     * 锁定状态
     */
    @TableField(value = Fields.LOGIN_LOCK_STATUS)
    private java.lang.Integer loginLockStatus;

    /**
     * 锁定开始时间
     */
    @TableField(value = Fields.LOGIN_LOCK_START_TIME)
    private java.lang.Long loginLockStartTime;

    /**
     * 锁定结束时间
     */
    @TableField(value = Fields.LOGIN_LOCK_END_TIME)
    private java.lang.Long loginLockEndTime;

    /**
     * 登录时间
     */
    @TableField(value = Fields.LOGIN_TIME)
    private java.lang.Long loginTime;

    /**
     * 登录ip
     */
    @TableField(value = Fields.LOGIN_IP)
    private java.lang.String loginIp;

    /**
     * 默认密码修改状态 0未修改 1已修改
     */
    @TableField(value = Fields.DEFAULT_PASSWORD_STATUS)
    private java.lang.Integer defaultPasswordStatus;


    public static class Fields {
        public static final String ID = "id";
        public static final String RESOURCE_ID = "resource_id";
        public static final String CLIENT = "client";
        public static final String USER_NAME = "user_name";
        public static final String REAL_NAME = "real_name";
        public static final String PHOTO_URI = "photo_uri";
        public static final String PASSWORD = "password";
        public static final String MOBILE = "mobile";
        public static final String GENDER = "gender";
        public static final String CREATE_USER = "create_user";
        public static final String CREATE_TIME = "create_time";
        public static final String LAST_MODIFY_TIME = "last_modify_time";
        public static final String LAST_MODIFY_USER = "last_modify_user";
        public static final String SALT = "salt";
        public static final String DISABLE_STATUS = "disable_status";
        public static final String FOUNDER = "founder";
        public static final String ACCOUNT_TYPE = "account_type";
        public static final String LOGIN_ERROR_COUNT = "login_error_count";
        public static final String LOGIN_LOCK_STATUS = "login_lock_status";
        public static final String LOGIN_LOCK_START_TIME = "login_lock_start_time";
        public static final String LOGIN_LOCK_END_TIME = "login_lock_end_time";
        public static final String LOGIN_TIME = "login_time";
        public static final String LOGIN_IP = "login_ip";
        public static final String DEFAULT_PASSWORD_STATUS = "default_password_status";
    }

}
