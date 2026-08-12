package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.security.base.dto.SecurityMenuDTO;
import com.mx.spring.security.web.service.ISecurityMenuService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@MxRestController
@RequestMapping("/menu")
@RequiredArgsConstructor
public class SecurityMenuController {

    private final ISecurityMenuService iMenuService;


    /**
     * 左侧导航栏
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/nav")
    public MxResult nav() {
        return MxResult.okData(iMenuService.nav());
    }


    /**
     * 菜单列表
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/list")
    @SaCheckPermission(value = SECURITY_MENU_LIST)
    public MxResult list() {
        return MxResult.okData(iMenuService.list());
    }

    /**
     * 添加菜单
     *
     * @param menuDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/create")
    @SaCheckPermission(value = SECURITY_MENU_CREATE)
    public MxResult create(@Validated SecurityMenuDTO menuDTO) {
        iMenuService.create(menuDTO.toBean());
        return MxResult.ok();
    }

    /**
     * 修改菜单
     *
     * @param id
     * @param menuDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/update")
    @SaCheckPermission(value = SECURITY_MENU_UPDATE)
    public MxResult update(@NotBlank(message = ID_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String id,
                           @Validated SecurityMenuDTO menuDTO) {
        iMenuService.update(id, menuDTO.toBean());
        return MxResult.ok();
    }

    /**
     * 菜单详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/detail")
    @SaCheckPermission(value = SECURITY_MENU_DETAIL)
    public MxResult detail(@NotBlank(message = ID_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String id) {
        return MxResult.okData(iMenuService.detail(id));
    }

    /**
     * 删除菜单
     *
     * @param id
     * @return
     * @throws Exception
     */
    @PostMapping("/delete")
    @SaCheckPermission(value = SECURITY_MENU_DELETE)
    public MxResult delete(@NotBlank(message = ID_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String id) {
        iMenuService.delete(id);
        return MxResult.ok();
    }

}
