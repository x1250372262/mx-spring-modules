package com.mx.spring.security.web.controller;

import cn.dev33.satoken.annotation.SaCheckPermission;
import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.support.i18n.I18nKey;
import com.mx.spring.dev.support.page.PageDTO;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.dto.SecurityUserDTO;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecurityUserListVO;
import com.mx.spring.security.base.vo.SecurityUserRoleVO;
import com.mx.spring.security.base.vo.SecurityUserVO;
import com.mx.spring.security.web.service.ISecurityUserService;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public Pages<SecurityUserListVO> list(String userName, String realName, Integer disableStatus, PageDTO pageDTO) {
        return iUserService.list(userName, realName, disableStatus, pageDTO.toBean());
    }


    /**
     * 人员下拉选
     *
     * @param disableStatus
     * @return
     * @throws Exception
     */
    @GetMapping("/select")
    public List<SecurityUser> select(Integer disableStatus) {
        return iUserService.select(disableStatus);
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
    public void create(@NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                       @I18nKey(PASSWORD_NOT_EMPTY_I18N_KEY)
                       String password,
                       @Validated SecurityUserDTO securityUserDTO) {
        iUserService.create(password, securityUserDTO.toBean());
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
    public void status(@PathVariable String id,
                       @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                       @I18nKey(LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY)
                       Long lastModifyTime,
                       @NotNull(message = STATUS_NOT_EMPTY_MSG)
                       @I18nKey(STATUS_NOT_EMPTY_I18N_KEY)
                       Integer status) {
        iUserService.status(id, lastModifyTime, status);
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
    public void unlock(@PathVariable String id,
                       @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                       @I18nKey(LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY)
                       Long lastModifyTime) {
        iUserService.unlock(id, lastModifyTime);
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
    public void resetPassword(@PathVariable String id,
                              @NotNull(message = LAST_MODIFY_TIME_NOT_EMPTY_MSG)
                              @I18nKey(LAST_MODIFY_TIME_NOT_EMPTY_I18N_KEY)
                              Long lastModifyTime) {
        iUserService.resetPassword(id, lastModifyTime);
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
    public SecurityUserVO detail(@PathVariable String id) {
        return iUserService.detail(id);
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
    public Pages<SecurityUserRoleVO> roleList(@NotBlank(message = USER_ID_NOT_EMPTY_MSG)
                                              @I18nKey(USER_ID_NOT_EMPTY_I18N_KEY)
                                              String userId,
                                              PageDTO pageDTO) {
        return iUserService.roleList(userId, pageDTO.toBean());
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
    public void roleCreate(@NotBlank(message = USER_ID_NOT_EMPTY_MSG)
                           @I18nKey(USER_ID_NOT_EMPTY_I18N_KEY)
                           String userId,
                           @NotBlank(message = ROLE_ID_NOT_EMPTY_MSG)
                           @I18nKey(ROLE_ID_NOT_EMPTY_I18N_KEY)
                           String roleId) {
        iUserService.roleCreate(userId, roleId);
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
    public void roleDelete(@NotEmpty(message = IDS_NOT_EMPTY_MSG)
                           @I18nKey(IDS_NOT_EMPTY_I18N_KEY)
                           @RequestParam(value = "ids[]", required = false) String[] ids) {
        iUserService.roleDelete(ids);
    }
}
