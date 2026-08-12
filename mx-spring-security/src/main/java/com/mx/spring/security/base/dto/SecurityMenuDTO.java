package com.mx.spring.security.base.dto;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.security.base.bean.SecurityMenuBean;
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
 * @create: 2022-04-20 00:00
 * @Description: 菜单信息
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SecurityMenuDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotBlank(message = PARENT_ID_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = PARENT_ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String parentId;

    @NotBlank(message = NAME_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = NAME_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
    private String name;

    private String i18nKey;

    private String icon;

    private String path;

    private String url;

    @NotNull(message = SORT_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = SORT_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
    private Integer sort;

    @NotNull(message = TYPE_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = TYPE_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
    private Integer type;

    @NotNull(message = HIDE_NOT_EMPTY_MSG)
    @I18n({@I18nKey(key = HIDE_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
    private Integer hideStatus;

    private String permission;

    public SecurityMenuBean toBean() throws MxException {
        return BeanUtil.copy(this, SecurityMenuBean::new);
    }

}
