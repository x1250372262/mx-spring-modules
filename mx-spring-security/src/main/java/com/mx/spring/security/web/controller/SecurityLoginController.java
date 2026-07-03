package com.mx.spring.security.web.controller;


import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nKey;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.base.dto.SecurityLoginInfoDTO;
import com.mx.spring.security.web.service.ISecurityLoginService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import static com.mx.spring.security.base.constant.PermissionConstant.*;
import static com.mx.spring.security.base.constant.SecurityConstants.UPDATE_PASSWORD_MODE_DEFAULT;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@MxRestController
@RequestMapping("/login")
@RequiredArgsConstructor
public class SecurityLoginController {

    private final ISecurityLoginService iSecurityLoginService;

    /**
     * 管理员登录
     *
     * @param userName
     * @param password
     * @return
     * @throws Exception
     */
    @PostMapping("/login")
    @NoLogin
    public MxResult login(@NotBlank(message = USER_NAME_NOT_EMPTY_MSG)
                          @I18nKey(USER_NAME_NOT_EMPTY_I18N_KEY)
                          String userName,
                          @NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                          @I18nKey(PASSWORD_NOT_EMPTY_I18N_KEY)
                          String password) throws Exception {
        return iSecurityLoginService.login(userName, password);
    }


    /**
     * 管理员退出
     *
     * @return
     * @return
     * @throws Exception
     */
    @PostMapping("/logout")
    @NoLogin
    public MxResult logout() throws Exception {
        return iSecurityLoginService.logout();
    }

    /**
     * 管理员信息
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/info")
    public MxResult info() throws Exception {
        return MxResult.ok().data(iSecurityLoginService.info());
    }

    /**
     * 修改管理员信息
     *
     * @param securityLoginInfoDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/update")
    public MxResult update(@Validated SecurityLoginInfoDTO securityLoginInfoDTO) throws Exception {
        return iSecurityLoginService.update(securityLoginInfoDTO.toBean());
    }


    /**
     * 修改密码
     *
     * @param oldPassword
     * @param newPassword
     * @param rePassword
     * @param mode
     * @return
     * @throws Exception
     */
    @PostMapping("/password")
    public MxResult password(@NotBlank(message = OLD_PASSWORD_NOT_EMPTY_MSG)
                             @I18nKey(OLD_PASSWORD_NOT_EMPTY_I18N_KEY)
                             String oldPassword,
                             @NotBlank(message = NEW_PASSWORD_NOT_EMPTY_MSG)
                             @I18nKey(NEW_PASSWORD_NOT_EMPTY_I18N_KEY)
                             String newPassword,
                             @NotBlank(message = RE_PASSWORD_NOT_EMPTY_MSG)
                             @I18nKey(RE_PASSWORD_NOT_EMPTY_I18N_KEY)
                             String rePassword,
                             @NotBlank(message = PASSWORD_MODEL_NOT_EMPTY_MSG)
                             @I18nKey(PASSWORD_MODEL_NOT_EMPTY_I18N_KEY)
                             @RequestParam(defaultValue = UPDATE_PASSWORD_MODE_DEFAULT, required = false) String mode) throws Exception {
        return iSecurityLoginService.password(oldPassword, newPassword, rePassword, mode);
    }

    /**
     * 管理员解锁
     *
     * @param id
     * @param password
     * @return
     * @throws Exception
     */
    @PostMapping("/unlock")
    @NoLogin
    public MxResult unlock(@NotBlank(message = ID_NOT_EMPTY_MSG)
                           @I18nKey(ID_NOT_EMPTY_I18N_KEY)
                           String id,
                           @NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                           @I18nKey(PASSWORD_NOT_EMPTY_I18N_KEY)
                           String password) throws Exception {
        return iSecurityLoginService.unlock(id, password);
    }

    /**
     * 管理员锁定
     *
     * @param id
     * @return
     * @throws Exception
     */
    @PostMapping("/lock")
    public MxResult lock(@NotBlank(message = ID_NOT_EMPTY_MSG)
                         @I18nKey(ID_NOT_EMPTY_I18N_KEY)
                         String id) throws Exception {
        return iSecurityLoginService.lock(id);
    }

    /**
     * 检查是否加锁
     *
     * @param id
     * @return
     * @throws Exception
     */
    @PostMapping("/check/lock")
    public MxResult checkLock(@NotBlank(message = ID_NOT_EMPTY_MSG)
                              @I18nKey(ID_NOT_EMPTY_I18N_KEY)
                              String id) throws Exception {
        return iSecurityLoginService.checkLock(id);
    }

}
