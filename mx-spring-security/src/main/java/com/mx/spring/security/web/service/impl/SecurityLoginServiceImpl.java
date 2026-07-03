package com.mx.spring.security.web.service.impl;

import cn.dev33.satoken.stp.SaTokenInfo;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.dev.util.DateUtil;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.bean.LoginResult;
import com.mx.spring.security.base.bean.LoginUser;
import com.mx.spring.security.base.bean.SecurityLoginInfoBean;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecurityLoginVO;
import com.mx.spring.security.base.vo.SecurityMenuNavVO;
import com.mx.spring.security.base.vo.SecurityUserVO;
import com.mx.spring.security.handler.Handler;
import com.mx.spring.security.handler.ILoginHandler;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import com.mx.spring.security.web.service.ISecurityLoginService;
import com.mx.spring.security.web.service.ISecurityMenuService;
import com.mx.spring.security.web.service.ISecurityUserRoleService;
import com.mx.spring.security.web.service.ISecurityUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import static com.mx.spring.security.base.code.SecurityCode.*;
import static com.mx.spring.security.base.constant.PermissionConstant.*;
import static com.mx.spring.security.base.constant.SecurityConstants.UPDATE_PASSWORD_MODE_UPDATE;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityLoginServiceImpl implements ISecurityLoginService {

    private final ISecurityUserMapper iSecurityUserMapper;
    private final ISecurityUserRoleService iSecurityUserRoleService;
    private final ISecurityMenuService iSecurityMenuService;
    private final ISecurityUserService iSecurityUserService;
    private final MxSecurityConfig config;
    private final ILoginHandler loginHandler;
    private final SaUtil saUtil;

    @Override
    @OperationLog(operationType = OperationType.LOGIN, title = LOG_LOGIN_TITLE_MSG, i18nKey = LOG_LOGIN_TITLE_I18N_KEY)
    public MxResult login(String userName, String password) throws Exception {
        Map<String, String> params = JakartaServletUtil.getParamMap(WebUtil.getRequest());
        MxResult r = loginHandler.loginBefore(params);
        if (Handler.error(r)) {
            return r;
        }
        SecurityUser securityUser = r.attr("securityUser");
        if (securityUser == null) {
            securityUser = iSecurityUserMapper.findByUserNameAndClient(userName, config.getClient());
        }
        if (securityUser == null) {
            return MxResult.create(SECURITY_LOGIN_USER_NAME_NOT_EXIST);
        }
        if (Objects.equals(Constants.BOOL_TRUE, securityUser.getDisableStatus())) {
            return MxResult.create(SECURITY_LOGIN_USER_DISABLE);
        }
        //锁住了
        if (Objects.equals(Constants.BOOL_TRUE, securityUser.getLoginLockStatus()) && System.currentTimeMillis() < securityUser.getLoginLockEndTime()) {
            String msg = SECURITY_LOGIN_USER_LOCKED.msg();
            msg = StrUtil.format(msg, DateUtil.formatTime(securityUser.getLoginLockEndTime(), DateUtil.YYYY_MM_DD_HH_MM_SS));
            return MxResult.create(SECURITY_LOGIN_USER_LOCKED.code()).msg(msg);
        } else if (Objects.equals(Constants.BOOL_TRUE, securityUser.getLoginLockStatus()) && System.currentTimeMillis() > securityUser.getLoginLockEndTime()) {
            securityUser.setLoginLockStatus(Constants.BOOL_FALSE);
            securityUser.setLoginErrorCount(0);
            securityUser.setLoginLockStartTime(0L);
            securityUser.setLoginLockEndTime(0L);
        }

        password = DigestUtil.md5Hex(Base64.encode((password + securityUser.getSalt()).getBytes(StandardCharsets.UTF_8)));
        if (!password.equals(securityUser.getPassword())) {
            r = loginHandler.loginFail(params, securityUser);
            if (Handler.error(r)) {
                return r;
            }
            //次数+1 到数之后直接冻结
            securityUser.setLoginErrorCount(securityUser.getLoginErrorCount() + 1);
            //冻结了 配置设置了错误次数 并且实际错误次数大于等于设置的错误次数
            if (config.getErrorCount() > 0 && securityUser.getLoginErrorCount() >= config.getErrorCount()) {
                securityUser.setLoginLockStatus(Constants.BOOL_TRUE);
                securityUser.setLoginLockStartTime(System.currentTimeMillis());
                securityUser.setLoginLockEndTime(System.currentTimeMillis() + DateUtil.DAY);
            }
            iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getLoginErrorCount, SecurityUser::getLoginLockStatus,
                    SecurityUser::getLoginLockStartTime, SecurityUser::getLoginLockEndTime));
            return MxResult.create(SECURITY_LOGIN_USER_NAME_OR_PASSWORD_ERROR);
        }
        r = loginHandler.loginSuccess(params, securityUser);
        if (Handler.error(r)) {
            return r;
        }
        //重置时间和次数
        securityUser.setLoginLockStatus(Constants.BOOL_FALSE);
        securityUser.setLoginErrorCount(0);
        securityUser.setLoginLockStartTime(0L);
        securityUser.setLoginLockEndTime(0L);
        securityUser.setLoginTime(System.currentTimeMillis());
        securityUser.setLoginIp(JakartaServletUtil.getClientIP(WebUtil.getRequest()));
        iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getLoginErrorCount, SecurityUser::getLoginLockStatus,
                SecurityUser::getLoginLockStartTime, SecurityUser::getLoginLockEndTime, SecurityUser::getLoginIp, SecurityUser::getLoginTime));
        StpUtil.login(securityUser.getId(), config.getDevice());
        SaTokenInfo saTokenInfo = StpUtil.getTokenInfo();
        LoginResult loginResult = BeanUtil.copy(saTokenInfo, LoginResult::new);
        loginResult.setAttrs(r.attrs());
        doLogin(loginResult, securityUser);
        //登录完成的事件  不处理成功失败
        loginHandler.loginComplete(params, securityUser, saTokenInfo);
        return MxResult.ok().data(loginResult);
    }

    @Override
    @OperationLog(operationType = OperationType.LOGIN, title = LOG_SCAN_LOGIN_TITLE_MSG, i18nKey = LOG_SCAN_LOGIN_TITLE_I18N_KEY)
    public MxResult scanLogin(SecurityUser securityUser) throws Exception {
        Map<String, String> params = JakartaServletUtil.getParamMap(WebUtil.getRequest());
        MxResult r = loginHandler.loginSuccess(params, securityUser);
        if (Handler.error(r)) {
            return r;
        }
        //重置时间和次数
        securityUser.setLoginLockStatus(Constants.BOOL_FALSE);
        securityUser.setLoginErrorCount(0);
        securityUser.setLoginLockStartTime(0L);
        securityUser.setLoginLockEndTime(0L);
        securityUser.setLoginTime(System.currentTimeMillis());
        securityUser.setLoginIp(JakartaServletUtil.getClientIP(WebUtil.getRequest()));
        iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getLoginErrorCount, SecurityUser::getLoginLockStatus,
                SecurityUser::getLoginLockStartTime, SecurityUser::getLoginLockEndTime, SecurityUser::getLoginIp, SecurityUser::getLoginTime));
        StpUtil.login(securityUser.getId(), config.getDevice());
        SaTokenInfo saTokenInfo = StpUtil.getTokenInfo();
        LoginResult loginResult = BeanUtil.copy(saTokenInfo, LoginResult::new);
        doLogin(loginResult, securityUser);
        //登录完成的事件  不处理成功失败
        loginHandler.loginComplete(params, securityUser, saTokenInfo);
        return MxResult.ok().data(loginResult);
    }

    private void doLogin(LoginResult loginResult, SecurityUser securityUser) throws Exception {
        //设置用户到缓存
        List<String> permissionList = cacheUser(securityUser);
        //处理菜单数据
        List<SecurityMenuNavVO> navList = iSecurityMenuService.navList(securityUser.getId(), permissionList, Objects.equals(Constants.BOOL_TRUE, securityUser.getFounder()));
        loginResult.setNavList(navList);
        //处理用户数据
        SecurityUserVO securityUserVO = iSecurityUserService.detailInfo(securityUser.getId());
        loginResult.setUserInfo(securityUserVO);
        //处理权限数据
        loginResult.setPermissionList(permissionList);
        if (config.getCheckDefaultPassword() && Objects.equals(Constants.BOOL_FALSE, securityUser.getDefaultPasswordStatus())) {
            saUtil.setDefaultPassword(securityUser.getId());
        }
        loginResult.setDefaultPasswordStatus(securityUser.getDefaultPasswordStatus());
    }


    @Override
    @OperationLog(operationType = OperationType.LOGIN, title = LOG_LOGOUT_TITLE_MSG, i18nKey = LOG_LOGOUT_TITLE_I18N_KEY)
    public MxResult logout() throws Exception {
        Map<String, String> params = JakartaServletUtil.getParamMap(WebUtil.getRequest());
        String loginId = saUtil.loginId();
        MxResult r = loginHandler.logoutBefore(params, loginId);
        if (Handler.error(r)) {
            return r;
        }
        saUtil.clearUser();
        saUtil.clearPermission();
        StpUtil.logout(loginId, config.getDevice());
        r = loginHandler.logoutAfter(params, loginId);
        if (Handler.error(r)) {
            return r;
        }
        return MxResult.ok();
    }

    public List<String> cacheUser(SecurityUser securityUser) throws Exception {
        LoginUser loginUser = BeanUtil.copy(securityUser, LoginUser::new);
        //设置用户信息到redis
        saUtil.cacheUser(loginUser);
        //设置权限到redis
        //先删除redis的数据
        List<String> permissionList = iSecurityUserRoleService.securityUserPermissionList(securityUser.getId());
        saUtil.cachePermission(loginUser.getId(), permissionList);
        return permissionList;
    }


    @Override
    public SecurityLoginVO info() throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(saUtil.loginId());
        SecurityLoginVO securityUserVO = BeanUtil.copy(securityUser, SecurityLoginVO::new);
        return BeanUtil.copy(securityUserVO, SecurityLoginVO::new);
    }

    @Override
    @OperationLog(operationType = OperationType.UPDATE, title = LOG_ADMIN_UPDATE_TITLE_MSG, i18nKey = LOG_ADMIN_UPDATE_TITLE_I18N_KEY)
    public MxResult update(SecurityLoginInfoBean securityLoginInfoBean) throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(saUtil.loginId());
        if (securityUser == null) {
            return MxResult.noData();
        }
        securityUser = BeanUtil.duplicate(securityLoginInfoBean, securityUser);
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());

       iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getRealName, SecurityUser::getPhotoUri, SecurityUser::getMobile, SecurityUser::getGender, SecurityUser::getLastModifyTime, SecurityUser::getLastModifyUser));
        //处理用户数据
        SecurityUserVO securityUserVO = iSecurityUserService.detailInfo(securityUser.getId());
        return MxResult.result(securityUser).attr("userInfo", securityUserVO);
    }

    @Override
    @OperationLog(operationType = OperationType.UPDATE, title = LOG_ADMIN_UPDATE_PASSWORD_TITLE_MSG, i18nKey = LOG_ADMIN_UPDATE_PASSWORD_TITLE_I18N_KEY)
    public MxResult password(String oldPassword, String newPassword, String rePassword, String mode) throws Exception {
        if (!newPassword.equals(rePassword)) {
            return MxResult.create(SECURITY_USER_PASSWORD_NOT_SAME);
        }
        SecurityUser securityUser = iSecurityUserMapper.selectById(saUtil.loginId());
        if (securityUser == null) {
            return MxResult.noData();
        }
        oldPassword = DigestUtil.md5Hex(Base64.encode((oldPassword + securityUser.getSalt()).getBytes(StandardCharsets.UTF_8)));
        if (!oldPassword.equals(securityUser.getPassword())) {
            return MxResult.create(SECURITY_USER_OLD_PASSWORD_ERROR);
        }
        newPassword = DigestUtil.md5Hex(Base64.encode((newPassword + securityUser.getSalt()).getBytes(StandardCharsets.UTF_8)));
        if (newPassword.equals(securityUser.getPassword())) {
            return MxResult.create(SECURITY_USER_NEW_PASSWORD_NOT_SAME_OLD_PASSWORD);
        }
        securityUser.setPassword(newPassword);
        securityUser.setLastModifyTime(System.currentTimeMillis());
        securityUser.setLastModifyUser(securityUser.getId());
        List<SFunction<SecurityUser, ?>> fields = new java.util.ArrayList<>(List.of(SecurityUser::getPassword, SecurityUser::getLastModifyUser, SecurityUser::getLastModifyTime));
        if (config.getCheckDefaultPassword() && UPDATE_PASSWORD_MODE_UPDATE.equals(mode)) {
            securityUser.setDefaultPasswordStatus(Constants.BOOL_TRUE);
            saUtil.removeDefaultPassword(securityUser.getId());
            fields.add(SecurityUser::getDefaultPasswordStatus);
        }
        int result = iSecurityUserMapper.update(securityUser, fields);
        return MxResult.result(result);
    }


    @Override
    @OperationLog(operationType = OperationType.OTHER, title = LOG_UNLOCK_TITLE_MSG, i18nKey = LOG_UNLOCK_TITLE_I18N_KEY)
    public MxResult unlock(String id, String password) throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(id, List.of(SecurityUser::getPassword, SecurityUser::getSalt));
        password = DigestUtil.md5Hex(Base64.encode((password + securityUser.getSalt()).getBytes(StandardCharsets.UTF_8)));
        if (password.equals(securityUser.getPassword())) {
            saUtil.unlock(id);
            return MxResult.ok();
        }
        return MxResult.fail();
    }

    @Override
    @OperationLog(operationType = OperationType.OTHER, title = LOG_LOCK_TITLE_MSG, i18nKey = LOG_LOCK_TITLE_I18N_KEY)
    public MxResult lock(String id) throws Exception {
        saUtil.lock(id);
        return MxResult.ok();
    }

    @Override
    public MxResult checkLock(String id) throws Exception {
        boolean isLock = saUtil.checkLock(id);
        if (isLock) {
            return MxResult.ok();
        }
        return MxResult.fail();
    }
}
