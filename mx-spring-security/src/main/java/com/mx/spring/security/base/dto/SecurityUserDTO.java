package com.mx.spring.security.base.dto;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.security.base.bean.SecurityUserBean;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;

import static com.mx.spring.security.base.constant.PermissionConstant.*;

/**
 * @Author: mengxiang.
 * @create: 2021-09-03 15:08
 * @Description:
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityUserDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 用户名
     */
    @NotBlank(message = USER_NAME_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = USER_NAME_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String userName;

    /**
     * 真实姓名
     */
    @NotBlank(message = REAL_NAME_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = REAL_NAME_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String realName;

    /**
     * 头像
     */
    private String photoUri;

    /**
     * 手机号
     */
    @NotBlank(message = MOBILE_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = MOBILE_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String mobile;

    /**
     * 性别
     */
    @NotNull(message = GENDER_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = GENDER_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
    private Integer gender;

    public SecurityUserBean toBean() throws MxException {
        return BeanUtil.copy(this, SecurityUserBean::new);
    }
}
