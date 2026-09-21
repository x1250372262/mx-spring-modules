package com.mx.spring.security.base.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * SSO 标识响应，供管理端前端拼接跳转地址
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SecuritySsoVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 标识，放到跳转地址的 code 参数里
     */
    private String code;

    /**
     * 公司端 SSO 页面地址
     */
    private String pageUrl;
}
