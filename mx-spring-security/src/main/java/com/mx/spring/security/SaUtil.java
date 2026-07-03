package com.mx.spring.security;

import cn.dev33.satoken.config.SaTokenConfig;
import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.security.adapter.ICacheStorageAdapter;
import com.mx.spring.security.base.bean.LoginUser;
import com.mx.spring.security.base.config.MxSecurityConfig;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;

import static com.mx.spring.security.base.constant.SecurityConstants.*;

@Component
@RequiredArgsConstructor
public class SaUtil {

    private final MxSecurityConfig mxSecurityConfig;
    private final SaTokenConfig saTokenConfig;
    private final ICacheStorageAdapter cacheStoreAdapter;

    public boolean isFounder(String loginId) throws Exception {
        if (StringUtils.isBlank(loginId)) {
            loginId = loginId();
        }
        if (StringUtils.isBlank(loginId)) {
            return false;
        }
        LoginUser loginUser = user(loginId);
        if (loginUser == null) {
            return false;
        }
        return Objects.equals(loginUser.getFounder(), Constants.BOOL_TRUE);
    }

    public boolean isFounder() throws Exception {
        return isFounder(loginId());
    }

    /**
     * 获取登录用户id
     *
     * @return
     * @throws Exception
     */
    public String loginId() throws Exception {
        return loginId(token());
    }

    /**
     * 获取登录用户id
     *
     * @param token
     * @return
     * @throws Exception
     */
    public String loginId(String token) throws Exception {
        return (String) StpUtil.getLoginIdByToken(token);
    }

    /**
     * 获取前端传过来的token
     *
     * @return
     * @throws Exception
     */
    public String token() throws Exception {
        return WebUtil.getRequest().getHeader(saTokenConfig.getTokenName());
    }

    public LoginUser user(String loginId) throws Exception {
        String userKey = StrUtil.format(USER_INFO, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        return cacheStoreAdapter.getUser(userKey);
    }

    public LoginUser user() throws Exception {
        return user(loginId());
    }

    public void lock(String loginId) throws Exception {
        String lockKey = StrUtil.format(LOCK_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.lock(lockKey, loginId);
    }

    public void unlock(String loginId) throws Exception {
        String lockKey = StrUtil.format(LOCK_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.unlock(lockKey);
    }

    public boolean checkLock(String loginId) throws Exception {
        String lockKey = StrUtil.format(LOCK_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        return cacheStoreAdapter.checkLock(lockKey);
    }

    public void setDefaultPassword(String loginId) throws Exception {
        String defaultPasswordKey = StrUtil.format(UPDATE_DEFAULT_PASSWORD_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.setDefaultPasswordKey(defaultPasswordKey, loginId);
    }

    public void removeDefaultPassword(String loginId) throws Exception {
        String defaultPasswordKey = StrUtil.format(UPDATE_DEFAULT_PASSWORD_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.removeDefaultPasswordKey(defaultPasswordKey);
    }

    public boolean checkDefaultPassword(String loginId) throws Exception {
        String defaultPasswordKey = StrUtil.format(UPDATE_DEFAULT_PASSWORD_KEY, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        return cacheStoreAdapter.checkDefaultPassword(defaultPasswordKey);
    }

    public List<String> permissionList(Object loginId) throws Exception {
        String permissionKey = StrUtil.format(PERMISSION_LIST, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        return cacheStoreAdapter.permissionList(permissionKey);
    }

    public void cachePermission(Object loginId, List<String> permissionList) throws Exception {
        if (loginId == null || permissionList == null) {
            return;
        }
        String permissionKey = StrUtil.format(PERMISSION_LIST, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.cachePermission(permissionKey, permissionList);
    }

    public void cacheUser(LoginUser loginUser) throws Exception {
        if (loginUser == null) {
            throw new RuntimeException("loginUser is null");
        }
        String userKey = StrUtil.format(USER_INFO, mxSecurityConfig.getProject(), loginUser.getClient(), mxSecurityConfig.getDevice(), loginUser.getId());
        cacheStoreAdapter.cacheUser(userKey, loginUser);
    }

    public void clearPermission() throws Exception {
        String loginId = loginId();
        if (StringUtils.isBlank(loginId)) {
            return;
        }
        String permissionKey = StrUtil.format(PERMISSION_LIST, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.clearPermission(permissionKey);
    }

    public void clearUser() throws Exception {
        String loginId = loginId();
        if (StringUtils.isBlank(loginId)) {
            return;
        }
        String userKey = StrUtil.format(USER_INFO, mxSecurityConfig.getProject(), mxSecurityConfig.getClient(), mxSecurityConfig.getDevice(), loginId);
        cacheStoreAdapter.clearUser(userKey);
    }
}
