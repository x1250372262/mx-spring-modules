package com.mx.spring.security.web.controller;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nKey;
import com.mx.spring.security.base.annotation.NoLogin;
import com.mx.spring.security.web.service.ISecurityScanLoginService;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@RestController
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
    public MxResult generateQrcode() throws Exception {
        return iSecurityScanLoginService.generateQrcode();
    }

    /**
     * 轮询检查二维码
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/check/qrcode")
    public MxResult checkQrcode(@NotBlank(message = "二维码标志不能为空")
                                @I18nKey(SCAN_QR_CODE_FLAG_NOT_EMPTY_I18N_KEY)
                                @RequestParam String loginKey) throws Exception {
        return iSecurityScanLoginService.checkQrcode(loginKey);
    }

    /**
     * 登录
     *
     * @return
     * @throws Exception
     */
    @PostMapping("/")
    public MxResult login(@NotBlank(message = SCAN_LOGIN_ID_NOT_EMPTY_MSG)
                          @I18nKey(SCAN_LOGIN_ID_NOT_EMPTY_I18N_KEY)
                          @RequestParam String loginId,
                          @NotBlank(message = SCAN_QR_CODE_FLAG_NOT_EMPTY_MSG)
                          @RequestParam String loginKey) throws Exception {
        return iSecurityScanLoginService.login(loginId, loginKey);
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
                         @I18nKey(SCAN_LOGIN_KEY_NOT_EMPTY_I18N_KEY)
                         @RequestParam String loginKey) throws Exception {
        return iSecurityScanLoginService.scan(loginKey);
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
                                @I18nKey(SCAN_LOGIN_KEY_NOT_EMPTY_I18N_KEY)
                                @RequestParam String loginKey) throws Exception {
        return iSecurityScanLoginService.cancelLogin(loginKey);
    }
}
