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
 * security_operation_log
 *
 * @author mx-maven-plugin
 * @date 2026/07/03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName(value = SecurityOperationLog.TABLE_NAME, keepGlobalPrefix = true)
public class SecurityOperationLog implements Serializable {

    public static final String TABLE_NAME = "security_operation_log";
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
     * 标题
     */
    @TableField(value = Fields.TITLE)
    private java.lang.String title;

    /**
     * 类型具体看配置
     */
    @TableField(value = Fields.TYPE)
    private java.lang.String type;

    /**
     * 类型名称
     */
    @TableField(value = Fields.TYPE_NAME)
    private java.lang.String typeName;

    /**
     * 操作人
     */
    @TableField(value = Fields.USER_ID)
    private java.lang.String userId;

    /**
     * 操作人名称
     */
    @TableField(value = Fields.USER_NAME)
    private java.lang.String userName;

    /**
     * 创建时间
     */
    @TableField(value = Fields.CREATE_TIME)
    private java.lang.Long createTime;

    /**
     * 请求路径
     */
    @TableField(value = Fields.REQUEST_URL)
    private java.lang.String requestUrl;

    /**
     * 请求参数
     */
    @TableField(value = Fields.REQUEST_PARAM)
    private java.lang.String requestParam;

    /**
     * 返回错误码
     */
    @TableField(value = Fields.RETURN_CODE)
    private java.lang.String returnCode;

    /**
     * 返回错误信息
     */
    @TableField(value = Fields.RETURN_MESSAGE)
    private java.lang.String returnMessage;

    /**
     * 返回结果
     */
    @TableField(value = Fields.RETURN_RESULT)
    private java.lang.String returnResult;

    /**
     * 类名称
     */
    @TableField(value = Fields.CLASS_NAME)
    private java.lang.String className;

    /**
     * 方法名
     */
    @TableField(value = Fields.METHOD_NAME)
    private java.lang.String methodName;

    /**
     * ip地址
     */
    @TableField(value = Fields.IP)
    private java.lang.String ip;

    /**
     * 位置
     */
    @TableField(value = Fields.LOCATION)
    private java.lang.String location;

    /**
     * 操作系统
     */
    @TableField(value = Fields.OS)
    private java.lang.String os;

    /**
     * 浏览器
     */
    @TableField(value = Fields.BROWSER)
    private java.lang.String browser;


    public static class Fields {
        public static final String ID = "id";
        public static final String RESOURCE_ID = "resource_id";
        public static final String CLIENT = "client";
        public static final String TITLE = "title";
        public static final String TYPE = "type";
        public static final String TYPE_NAME = "type_name";
        public static final String USER_ID = "user_id";
        public static final String USER_NAME = "user_name";
        public static final String CREATE_TIME = "create_time";
        public static final String REQUEST_URL = "request_url";
        public static final String REQUEST_PARAM = "request_param";
        public static final String RETURN_CODE = "return_code";
        public static final String RETURN_MESSAGE = "return_message";
        public static final String RETURN_RESULT = "return_result";
        public static final String CLASS_NAME = "class_name";
        public static final String METHOD_NAME = "method_name";
        public static final String IP = "ip";
        public static final String LOCATION = "location";
        public static final String OS = "os";
        public static final String BROWSER = "browser";
    }

}
