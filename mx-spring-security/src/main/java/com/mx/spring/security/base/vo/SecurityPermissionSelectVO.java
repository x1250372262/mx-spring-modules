package com.mx.spring.security.base.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityPermissionSelectVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String groupName;

    private List<SecurityPermissionVO> permissionVOList;

}
