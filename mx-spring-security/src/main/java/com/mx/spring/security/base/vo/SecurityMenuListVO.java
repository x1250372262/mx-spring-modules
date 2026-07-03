package com.mx.spring.security.base.vo;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;
import java.util.Map;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 菜单信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityMenuListVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String text;

    private String state;

    private String icon;

    private Integer sort;

    @JsonProperty(value = "a_attr")
    private Map<Object, Object> attr;

    private List<SecurityMenuListVO> children;

}
