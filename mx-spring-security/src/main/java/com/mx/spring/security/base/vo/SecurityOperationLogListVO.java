package com.mx.spring.security.base.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serial;
import java.io.Serializable;

@Data
@AllArgsConstructor
@NoArgsConstructor
@SuperBuilder
public class SecurityOperationLogListVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String id;

    private String title;

    private String typeName;

    private String returnCode;

    private String userName;

    private Long createTime;

    private String requestUrl;

    private String ip;

    private String location;

}
