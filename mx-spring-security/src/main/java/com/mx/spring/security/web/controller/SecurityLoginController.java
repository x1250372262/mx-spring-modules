package com.mx.spring.security.web.controller;


import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.dto.SecurityLoginInfoDTO;
import com.mx.spring.security.base.enums.OperationType;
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
    @OperationLog(operationType = OperationType.LOGIN, title = LOG_LOGIN_TITLE_MSG, i18nKey = LOG_LOGIN_TITLE_I18N_KEY)
    public MxResult login(@NotBlank(message = USER_NAME_NOT_EMPTY_MSG)
                          @I18n({@I18nKey(key = USER_NAME_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                          String userName,
                          @NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                          @I18n({@I18nKey(key = PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                          String password) {
        return MxResult.okData(iSecurityLoginService.login(userName, password));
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
    @OperationLog(operationType = OperationType.LOGIN, title = LOG_LOGOUT_TITLE_MSG, i18nKey = LOG_LOGOUT_TITLE_I18N_KEY)
    public MxResult logout() {
        iSecurityLoginService.logout();
        return MxResult.ok();
    }

    /**
     * 管理员信息
     *
     * @return
     * @throws Exception
     */
    @GetMapping("/info")
    public MxResult info() {
        return MxResult.okData(iSecurityLoginService.info());
    }

    /**
     * 修改管理员信息
     *
     * @param securityLoginInfoDTO
     * @return
     * @throws Exception
     */
    @PostMapping("/update")
    public MxResult update(@Validated SecurityLoginInfoDTO securityLoginInfoDTO) {
        return MxResult.okData(iSecurityLoginService.update(securityLoginInfoDTO.toBean()));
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
                             @I18n({@I18nKey(key = OLD_PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                             String oldPassword,
                             @NotBlank(message = NEW_PASSWORD_NOT_EMPTY_MSG)
                             @I18n({@I18nKey(key = NEW_PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                             String newPassword,
                             @NotBlank(message = RE_PASSWORD_NOT_EMPTY_MSG)
                             @I18n({@I18nKey(key = RE_PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                             String rePassword,
                             @NotBlank(message = PASSWORD_MODEL_NOT_EMPTY_MSG)
                             @I18n({@I18nKey(key = PASSWORD_MODEL_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                             @RequestParam(defaultValue = UPDATE_PASSWORD_MODE_DEFAULT, required = false) String mode) {
        iSecurityLoginService.password(oldPassword, newPassword, rePassword, mode);
        return MxResult.ok();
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
                           @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String id,
                           @NotBlank(message = PASSWORD_NOT_EMPTY_MSG)
                           @I18n({@I18nKey(key = PASSWORD_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                           String password) {
        iSecurityLoginService.unlock(id, password);
        return MxResult.ok();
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
                         @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                         String id) {
        iSecurityLoginService.lock(id);
        return MxResult.ok();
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
                              @I18n({@I18nKey(key = ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                              String id) {
        iSecurityLoginService.checkLock(id);
        return MxResult.ok();
    }

}
