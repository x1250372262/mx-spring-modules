package com.mx.spring.security.web.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.DigestUtil;
import cn.hutool.extra.servlet.JakartaServletUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.dev.util.WebUtil;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.bean.SecurityUserBean;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.model.SecurityUserRole;
import com.mx.spring.security.base.vo.SecurityUserListVO;
import com.mx.spring.security.base.vo.SecurityUserRoleVO;
import com.mx.spring.security.base.vo.SecurityUserVO;
import com.mx.spring.security.handler.Handler;
import com.mx.spring.security.handler.IResourceHandler;
import com.mx.spring.security.handler.IUserHandler;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import com.mx.spring.security.web.mapper.ISecurityUserRoleMapper;
import com.mx.spring.security.web.service.ISecurityUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static com.mx.spring.security.base.code.SecurityCode.SECURITY_USER_ROLE_EXISTS;
import static com.mx.spring.security.base.constant.PermissionConstant.*;
import static com.mx.spring.security.base.constant.SecurityConstants.DEFAULT_PASSWORD;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityUserServiceImpl implements ISecurityUserService {

    private final ISecurityUserMapper iSecurityUserMapper;
    private final ISecurityUserRoleMapper iSecurityUserRoleMapper;
    private final MxSecurityConfig config;
    private final IUserHandler userHandler;
    private final IResourceHandler resourceHandler;
    private final SaUtil saUtil;


    @Override
    public MxResult list(String userName, String realName, Integer disableStatus, PageBean pageBean) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.USER, saUtil.loginId()), config.getClient());
        Page<SecurityUserListVO> resultData = iSecurityUserMapper.findAll(userName, realName, disableStatus, config.getClient(), resourceId, PageHelper.in(pageBean));
        return MxResult.ok().data(PageHelper.out(resultData));
    }

    @Override
    public MxResult select(Integer disableStatus) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.USER, saUtil.loginId()), config.getClient());
        List<SecurityUser> resultSet = iSecurityUserMapper.findByDisableStatusAndClientAndResourceId(disableStatus, config.getClient(), resourceId);
        return MxResult.ok().data(resultSet);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OperationLog(operationType = OperationType.CREATE, title = LOG_USER_CREATE_TITLE_MSG, i18nKey = LOG_USER_CREATE_TITLE_I18N_KEY)
    public MxResult create(String password, SecurityUserBean userBean) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.USER, saUtil.loginId()), config.getClient());
        Map<String, String> params = JakartaServletUtil.getParamMap(WebUtil.getRequest());
        MxResult r = userHandler.createBefore(params);
        if (Handler.error(r)) {
            return r;
        }
        SecurityUser securityUser = iSecurityUserMapper.findByUserNameAndClientAndResourceId(userBean.getUserName(), config.getClient(), resourceId);
        if (securityUser != null) {
            return MxResult.sameData("用户名");
        }
        String salt = RandomUtil.randomString(6);
        password = DigestUtil.md5Hex(Base64.encode((password + salt).getBytes(StandardCharsets.UTF_8)));
        securityUser = BeanUtil.copy(userBean, SecurityUser::new);
        securityUser.setId(IdUtil.fastSimpleUUID());
        securityUser.setClient(config.getClient());
        securityUser.setResourceId(resourceId);
        securityUser.setPassword(password);
        securityUser.setCreateUser(saUtil.loginId());
        securityUser.setCreateTime(System.currentTimeMillis());
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());
        securityUser.setSalt(salt);
        r = userHandler.createAfter(params, securityUser);
        if (Handler.error(r)) {
            return r;
        }
        int result = iSecurityUserMapper.insert(securityUser);
        return MxResult.result(result);
    }

    @Override
    public MxResult detail(String id) throws Exception {
        return MxResult.ok().data(detailInfo(id));
    }

    @Override
    public SecurityUserVO detailInfo(String id) throws Exception {
        return iSecurityUserMapper.selectVoById(id, SecurityUserVO::new);
    }

    @Override
    @OperationLog(operationType = OperationType.OTHER, title = LOG_USER_UPDATE_STATUS_TITLE_MSG, i18nKey = LOG_USER_UPDATE_STATUS_TITLE_I18N_KEY)
    public MxResult status(String id, Long lastModifyTime, Integer status) throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(id);
        if (securityUser == null) {
            return MxResult.noData();
        }
        if (MxResult.checkVersion(securityUser.getLastModifyTime(), lastModifyTime)) {
            return MxResult.noVersion();
        }
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());
        securityUser.setDisableStatus(status);
        int result = iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getDisableStatus,SecurityUser::getLastModifyTime,SecurityUser::getLastModifyUser));
        return MxResult.result(result);
    }

    @Override
    @OperationLog(operationType = OperationType.OTHER, title = LOG_USER_UNLOCK_TITLE_MSG, i18nKey = LOG_USER_UNLOCK_TITLE_I18N_KEY)
    public MxResult unlock(String id, Long lastModifyTime) throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(id);
        if (securityUser == null) {
            return MxResult.noData();
        }
        if (MxResult.checkVersion(securityUser.getLastModifyTime(), lastModifyTime)) {
            return MxResult.noVersion();
        }
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());
        securityUser.setLoginErrorCount(0);
        securityUser.setLoginLockStatus(Constants.BOOL_FALSE);
        securityUser.setLoginLockStartTime(0L);
        securityUser.setLoginLockEndTime(0L);
        int result = iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getLastModifyTime,SecurityUser::getLastModifyUser,
                SecurityUser::getLoginErrorCount,SecurityUser::getLoginLockStatus,SecurityUser::getLoginLockStartTime,SecurityUser::getLoginLockEndTime));
        return MxResult.result(result);
    }

    @Override
    @OperationLog(operationType = OperationType.OTHER, title = LOG_USER_RESET_PASSWORD_TITLE_MSG, i18nKey = LOG_USER_RESET_PASSWORD_TITLE_I18N_KEY)
    public MxResult resetPassword(String id, Long lastModifyTime) throws Exception {
        SecurityUser securityUser = iSecurityUserMapper.selectById(id);
        if (securityUser == null) {
            return MxResult.noData();
        }
        if (MxResult.checkVersion(securityUser.getLastModifyTime(), lastModifyTime)) {
            return MxResult.noVersion();
        }
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());
        String password = DigestUtil.md5Hex(DEFAULT_PASSWORD.getBytes(StandardCharsets.UTF_8));
        password = DigestUtil.md5Hex(Base64.encode((password + securityUser.getSalt()).getBytes(StandardCharsets.UTF_8)));
        securityUser.setPassword(password);
        securityUser.setLastModifyUser(saUtil.loginId());
        securityUser.setLastModifyTime(System.currentTimeMillis());
        int result = iSecurityUserMapper.update(securityUser, List.of(SecurityUser::getLastModifyTime,SecurityUser::getLastModifyUser,SecurityUser::getPassword));
        return MxResult.result(result);
    }

    @Override
    public MxResult roleList(String userId, PageBean pageBean) throws Exception {
        Page<SecurityUserRoleVO> resultData = iSecurityUserRoleMapper.roleList(userId, config.getClient(), PageHelper.in(pageBean));
        return MxResult.ok().data(PageHelper.out(resultData));
    }

    @Override
    @OperationLog(operationType = OperationType.CREATE, title = LOG_USER_ROLE_CREATE_TITLE_MSG, i18nKey = LOG_USER_ROLE_CREATE_TITLE_I18N_KEY)
    public MxResult roleCreate(String userId, String roleId) throws Exception {
        SecurityUserRole securityUserRole = iSecurityUserRoleMapper.findByUserIdAndRoleIdAndClient(userId, roleId, config.getClient());
        if (securityUserRole != null) {
            return MxResult.create(SECURITY_USER_ROLE_EXISTS);
        }
        securityUserRole = SecurityUserRole.builder()
                .id(IdUtil.fastSimpleUUID())
                .userId(userId)
                .roleId(roleId)
                .client(config.getClient())
                .createUser(saUtil.loginId())
                .createTime(System.currentTimeMillis())
                .lastModifyUser(saUtil.loginId())
                .lastModifyTime(System.currentTimeMillis())
                .build();
        int result = iSecurityUserRoleMapper.insert(securityUserRole);
        return MxResult.result(result);
    }

    @Override
    @OperationLog(operationType = OperationType.DELETE, title = LOG_USER_ROLE_DELETE_TITLE_MSG, i18nKey = LOG_USER_ROLE_DELETE_TITLE_I18N_KEY)
    public MxResult roleDelete(String[] ids) throws Exception {
        return MxResult.result(iSecurityUserRoleMapper.deleteByIds(List.of(ids)));
    }

}
