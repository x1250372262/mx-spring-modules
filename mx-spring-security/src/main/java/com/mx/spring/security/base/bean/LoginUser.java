package com.mx.spring.security.base.bean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * 登录用户信息 DTO（从缓存中读取，与 SecurityUser 实体解耦）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String resourceId;

    private String client;

    private String userName;

    private String realName;

    private String photoUri;

    private String mobile;

    private Integer gender;

    private String createUser;

    private Long createTime;

    private Long lastModifyTime;

    private String lastModifyUser;

    private Integer disableStatus;

    private Integer founder;

    private Integer accountType;

    private Integer loginErrorCount;

    private Integer loginLockStatus;

    private Long loginLockStartTime;

    private Long loginLockEndTime;

    private Long loginTime;

    private String loginIp;
}
