package com.mx.spring.security.base.bean;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 角色bean
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SecurityRoleBean implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String name;

    private String remark;
}
