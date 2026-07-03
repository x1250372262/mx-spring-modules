package com.mx.spring.security.base.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 菜单信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityMenuNavVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String pid;

    private String name;

    private String i18nKey;

    private String value;

    private String icon;

    private String path;

    private String url;

    private Integer sort;

    private Integer type;

    private String permission;

}
