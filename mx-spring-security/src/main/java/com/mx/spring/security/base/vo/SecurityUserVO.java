package com.mx.spring.security.base.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class SecurityUserVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String userName;

    private String photoUri;

    private String realName;

    private Integer gender;

    private Integer founder;

    private Long lastModifyTime;

    private Integer loginErrorCount;

    private Long loginLockStartTime;

    private Long loginLockEndTime;

}
