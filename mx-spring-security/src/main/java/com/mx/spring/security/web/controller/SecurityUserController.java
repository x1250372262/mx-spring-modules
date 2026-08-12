package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.security.base.dto.SecurityUserDTO;
import com.mx.spring.security.web.service.ISecurityUserService;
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
@RequestMapping("/user")
@RequiredArgsConstructor
public class SecurityUserController {

    private final ISecurityUserService iUserService;


    /**
     * 人员列表
     *
     * @param userName
     * @param realName
     * @param disableStatus
     * @param pageDTO
     * @return
     * @throws Exception
     */
    @GetMapping("/list")
    @SaCheckPermission(SECURITY_USER_LIST)
    public MxResult list(String userName, String realName, Integer disableStatus, PageDTO pageDTO) {
        return MxResult.okData(iUserService.list(userName, realName, disableStatus, pageDTO.toBean()));
    }


    /**
     * 人员下拉选
     *
     * @param disableStatus
     * @return
     * @throws Exception
     */
    @GetMapping("/select")
    public MxResult select(Integer disableStatus) {
        return MxResult.okData(iUserService.select(disableStatus));
    }

    /**
     * 添加人员
     *
     * @param password
     * @param securityUserDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/create")
    @SaCheckPermission(SECURITY_USER_CREATE)
    public MxResult create(@NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String password,
                           @Validated SecurityUserDTO securityUserDTO) {
        iUserService.create(password, securityUserDTO.toBean());
        return MxResult.ok();
    }

    /**
     * 修改状态
     *
     * @param id
     * @param lastModifyTime
     * @param status
     * @return
     * @throws Exception
     */
    @PostMapping("/status/{id}")
    @SaCheckPermission(SECURITY_USER_UPDATE_STATUS)
    public MxResult status(@PathVariable String id,
                           @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
                           Long lastModifyTime,
                           @NotNull(message = STATUS_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = STATUS_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
                           Integer status) {
        iUserService.status(id, lastModifyTime, status);
        return MxResult.ok();
    }

    /**
     * 解锁
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    @PostMapping("/unlock/{id}")
    @SaCheckPermission(SECURITY_USER_UNLOCK)
    public MxResult unlock(@PathVariable String id,
                           @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
                           Long lastModifyTime) {
        iUserService.unlock(id, lastModifyTime);
        return MxResult.ok();
    }

    /**
     * 重置密码
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    @PostMapping("/resetPassword/{id}")
    @SaCheckPermission(SECURITY_USER_RESET_PASSWORD)
    public MxResult resetPassword(@PathVariable String id,
                                  @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                                  @I18n({@I18nKey(key = LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY, targetClass = NotNull.class)})
                                  Long lastModifyTime) {
        iUserService.resetPassword(id, lastModifyTime);
        return MxResult.ok();
    }

    /**
     * 人员详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    @GetMapping("/detail/{id}")
    @SaCheckPermission(SECURITY_USER_DETAIL)
    public MxResult detail(@PathVariable String id) {
        return MxResult.okData(iUserService.detail(id));
    }


    /**
     * 人员角色列表
     *
     * @param userId
     * @param pageDTO
     * @return
     * @throws Exception
     */
    @GetMapping("/role/list")
    @SaCheckPermission(SECURITY_USER_ROLE_LIST)
    public MxResult roleList(@NotBlank(message = USER_ID_NOT_EMPTY_MSG)
                             @I18n({@I18nKey(key = USER_ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                             String userId,
                             PageDTO pageDTO) {
        return MxResult.okData(iUserService.roleList(userId, pageDTO.toBean()));
    }

    /**
     * 添加人员角色
     *
     * @param userId
     * @param roleId
     * @return
     * @throws Exception
     */
    @PostMapping("/role/create")
    @SaCheckPermission(SECURITY_USER_ROLE_CREATE)
    public MxResult roleCreate(@NotBlank(message = USER_ID_NOT_EMPTY_MSG)
                               @I18n({@I18nKey(key = USER_ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                               String userId,
                               @NotBlank(message = ROLE_ID_NOT_EMPTY_MSG)
                               @I18n({@I18nKey(key = ROLE_ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                               String roleId) {
        iUserService.roleCreate(userId, roleId);
        return MxResult.ok();
    }

    /**
     * 删除人员角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    @PostMapping("/role/delete")
    @SaCheckPermission(SECURITY_USER_ROLE_DELETE)
    public MxResult roleDelete(@NotEmpty(message = IDS_NOT_EMPTY_MSG)
                               @I18n({@I18nKey(key = IDS_NOT_EMPTY_I18N_KEY, targetClass = NotEmpty.class)})
                               @RequestParam(value = "ids[]", required = false) String[] ids) {
        iUserService.roleDelete(ids);
        return MxResult.ok();
    }
}
