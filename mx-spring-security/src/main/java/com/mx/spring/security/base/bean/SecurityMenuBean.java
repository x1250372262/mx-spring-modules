package com.mx.spring.security.base.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 菜单bean
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityMenuBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String parentId;

    private String name;

    private String i18nKey;

    private String icon;

    private String path;

    private String url;

    private Integer sort;

    private Integer type;

    private Integer hideStatus;

    private String permission;

}
