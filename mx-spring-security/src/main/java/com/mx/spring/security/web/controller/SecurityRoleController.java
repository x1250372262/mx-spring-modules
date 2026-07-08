package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nKey;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.dto.SecurityRoleDTO;
import com.mx.spring.security.base.model.SecurityRole;
import com.mx.spring.security.base.vo.SecurityRoleVO;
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
    public Pages<SecurityRole> list(String name, PageDTO pageDTO) {
        return iRoleService.list(name, pageDTO.toBean());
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
    public void create(@Validated SecurityRoleDTO roleDTO) {
         iRoleService.create(roleDTO.toBean());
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
    public void update(@PathVariable String id,
                           @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                           @I18nKey(LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY)
                           Long lastModifyTime,
                           @Validated SecurityRoleDTO roleDTO) {
         iRoleService.update(id, lastModifyTime, roleDTO.toBean());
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
    public SecurityRoleVO detail(@PathVariable String id) {
        return iRoleService.detail(id);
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
    public void delete(@NotEmpty(message = IDS_NOT_EMPTY_MSG)
                           @I18nKey(IDS_NOT_EMPTY_I18N_KEY)
                           @RequestParam(value = "ids[]", required = false) String[] ids) {
         iRoleService.delete(ids);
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
    public JSONObject permissionList(@NotBlank(message = ID_NOT_EMPTY_MSG)
                                   @I18nKey(ID_NOT_EMPTY_I18N_KEY)
                                   String id) {
        return iRoleService.permissionList(id);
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
    public void permissionBind(@NotBlank(message = ID_NOT_EMPTY_MSG)
                                   @I18nKey(ID_NOT_EMPTY_I18N_KEY)
                                   String id,
                                   @RequestParam(value = "permissions[]", required = false) String[] permissions) {
         iRoleService.permissionBind(id, permissions);
    }


}
