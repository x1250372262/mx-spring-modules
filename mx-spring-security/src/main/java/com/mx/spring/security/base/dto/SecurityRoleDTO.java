package com.mx.spring.security.base.dto;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.security.base.bean.SecurityRoleBean;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

import static com.mx.spring.security.base.constant.PermissionConstant.*;

/**
 * @Author: mengxiang.
 * @create: 2022-04-20 00:00
 * @Description: 角色信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityRoleDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = NAME_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = NAME_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String name;
    private String remark;

    public SecurityRoleBean toBean() throws MxException {
        return BeanUtil.copy(this, SecurityRoleBean::new);
    }
}
