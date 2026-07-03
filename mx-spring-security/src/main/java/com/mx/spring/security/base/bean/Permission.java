package com.mx.spring.security.base.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @create: 2021-10-18 10:04
 * @Description:
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Permission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String groupName;

    private String groupI18nKey;

    private String name;

    private String nameI18nKey;

    private String code;

}
