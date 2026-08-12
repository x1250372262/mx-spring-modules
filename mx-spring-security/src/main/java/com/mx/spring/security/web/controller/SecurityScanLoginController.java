package com.mx.spring.security.web.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.web.service.ISecurityScanLoginService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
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
@RequestMapping("/scan/login")
@NoLogin
@RequiredArgsConstructor
public class SecurityScanLoginController {

    private final ISecurityScanLoginService iSecurityScanLoginService;


    /**
     * 生成登录二维码
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/generate/qrcode")
    public MxResult generateQrcode() {
        return MxResult.okData(iSecurityScanLoginService.generateQrcode());
    }

    /**
     * 轮询检查二维码
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/check/qrcode")
    public MxResult checkQrcode(@NotBlank(message = "二维码标志不能为空")
                                @I18n({@I18nKey(key = SCAN_QR_CODE_FLAG_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                                String loginKey) {
        return MxResult.okData(iSecurityScanLoginService.checkQrcode(loginKey));
    }

    /**
     * 登录
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/")
    public MxResult login(@NotBlank(message = SCAN_LOGIN_ID_NOT_EMPTY_MSG)
                          @I18n({@I18nKey(key = SCAN_LOGIN_ID_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                          String loginId,
                          @NotBlank(message = SCAN_QR_CODE_FLAG_NOT_EMPTY_MSG)
                          @I18n({@I18nKey(key = SCAN_QR_CODE_FLAG_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                          String loginKey) {
        iSecurityScanLoginService.login(loginId, loginKey);
        return MxResult.ok();
    }


    /**
     * 扫码
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    @PostMapping("/scan")
    public MxResult scan(@NotBlank(message = SCAN_LOGIN_KEY_NOT_EMPTY_MSG)
                         @I18n({@I18nKey(key = SCAN_LOGIN_KEY_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                         String loginKey) {
        iSecurityScanLoginService.scan(loginKey);
        return MxResult.ok();
    }


    /**
     * 扫码之后取消登录
     *
     * @param loginKey
     * @return
     * @throws Exception
     */
    @PostMapping("/cancel/login")
    public MxResult cancelLogin(@NotBlank(message = SCAN_LOGIN_KEY_NOT_EMPTY_MSG)
                                @I18n({@I18nKey(key = SCAN_LOGIN_KEY_NOT_EMPTY_I18N_KEY, targetClass = NotBlank.class)})
                                String loginKey) {
        iSecurityScanLoginService.cancelLogin(loginKey);
        return MxResult.ok();
    }
}
