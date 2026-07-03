package com.mx.spring.security.base.constant;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public class SecurityConstants {

    public static final String DEFAULT_PASSWORD = "123456";


    /**
     * 用户信息缓存key 项目名称:客户端:设备:userInfo:用户id
     */
    public final static String USER_INFO = "{}:{}:{}:userInfo:{}";

    /**
     * 缓存权限列表缓存key 项目名称:客户端:设备:permission:用户id
     */
    public final static String PERMISSION_LIST = "{}:{}:{}:permission:{}";

    /**
     * 锁定key 项目名称:客户端:设备:lockKey:用户id
     */
    public final static String LOCK_KEY = "{}:{}:{}:lockKey:{}";

    /**
     * 是否修改默认密码key  项目名称:客户端:设备:defaultPasswordKey:用户id
     */
    public final static String UPDATE_DEFAULT_PASSWORD_KEY = "{}:{}:{}:defaultPasswordKey:{}";

    /**
     * 二维码key  项目名称:qrcodeKey:登录key
     */
    public final static String QRCODE_KEY = "{}:qrcodeKey:{}";

    public final static String UPDATE_PASSWORD_MODE_UPDATE = "update";
    public final static String UPDATE_PASSWORD_MODE_DEFAULT = "default";
}
