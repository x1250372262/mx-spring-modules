package com.mx.spring.security.base.dto;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.support.i18n.I18nKey;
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
    @I18nKey(value = PARENT_ID_NOT_EMPTY_I18N_KEY)
    private String parentId;

    @NotBlank(message = NAME_NOT_EMPTY_MSG)
    @I18nKey(value = NAME_NOT_EMPTY_I18N_KEY)
    private String name;

    private String i18nKey;

    private String icon;

    private String path;

    private String url;

    @NotNull(message = SORT_NOT_EMPTY_MSG)
    @I18nKey(value = SORT_NOT_EMPTY_I18N_KEY)
    private Integer sort;

    @NotBlank(message = TYPE_NOT_EMPTY_MSG)
    @I18nKey(value = TYPE_NOT_EMPTY_I18N_KEY)
    private Integer type;

    @NotBlank(message = HIDE_NOT_EMPTY_MSG)
    @I18nKey(value = HIDE_NOT_EMPTY_I18N_KEY)
    private Integer hideStatus;

    private String permission;

    public SecurityMenuBean toBean() throws MxException {
        return BeanUtil.copy(this, SecurityMenuBean::new);
    }

}
