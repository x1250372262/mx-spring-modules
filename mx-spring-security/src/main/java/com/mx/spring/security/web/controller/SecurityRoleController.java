package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.security.base.dto.SecurityRoleDTO;
import com.mx.spring.security.web.service.ISecurityRoleService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@MxRestController
@RequestMapping("/role")
@RequiredArgsConstructor
public class SecurityRoleController {

    private final ISecurityRoleService iRoleService;


    /**
     * 角色列表
     *
     * @param pageDTO
     * @return
     * @throws Exception
     */
    @GetMapping("/list")
    @SaCheckPermission(value = SECURITY_ROLE_LIST)
    public MxResult list(String name, PageDTO pageDTO) {
        return MxResult.okData(iRoleService.list(name, pageDTO.toBean()));
    }

    /**
     * 添加角色
     *
     * @param roleDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/create")
    @SaCheckPermission(value = SECURITY_ROLE_CREATE)
    public MxResult create(@Validated SecurityRoleDTO roleDTO) {
        iRoleService.create(roleDTO.toBean());
        return MxResult.ok();
    }

    /**
     * 修改角色
     *
     * @param id
     * @param roleDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/update/{id}")
    @SaCheckPermission(value = SECURITY_ROLE_UPDATE)
    public MxResult update(@PathVariable String id,
                           @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
                           Long lastModifyTime,
                           @Validated SecurityRoleDTO roleDTO) {
        iRoleService.update(id, lastModifyTime, roleDTO.toBean());
        return MxResult.ok();
    }

    /**
     * 角色详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/detail/{id}")
    @SaCheckPermission(value = SECURITY_ROLE_DETAIL)
    public MxResult detail(@PathVariable String id) {
        return MxResult.okData(iRoleService.detail(id));
    }

    /**
     * 删除角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @PostMapping("/delete")
    @SaCheckPermission(value = SECURITY_ROLE_DELETE)
    public MxResult delete(@NotEmpty(message = IDS_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = IDS_NOT_EMPTY_I18N_KEY, targetClass = NotEmpty.class)})
                           @RequestParam(value = "ids[]", required = false) String[] ids) {
        iRoleService.delete(ids);
        return MxResult.ok();
    }


    /**
     * 角色权限列表
     *
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/permission/list")
    @SaCheckPermission(value = SECURITY_ROLE_PERMISSION_LIST)
    public MxResult permissionList(@NotBlank(message = ID_NOT_EMPTY_MSG)
                                   @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                                   String id) {
        return MxResult.okData(iRoleService.permissionList(id));
    }


    /**
     * 角色权限绑定
     *
     * @param id
     * @param permissions
     * @return
     * @throws Exception
     */
    @PostMapping("/permission/bind")
    @SaCheckPermission(value = SECURITY_ROLE_PERMISSION_BIND)
    public MxResult permissionBind(@NotBlank(message = ID_NOT_EMPTY_MSG)
                                   @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                                   String id,
                                   @RequestParam(value = "permissions[]", required = false) String[] permissions) {
        iRoleService.permissionBind(id, permissions);
        return MxResult.ok();
    }


}
