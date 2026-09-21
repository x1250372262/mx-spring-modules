package com.mx.spring.security.web.service.impl;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.IdUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.mx.spring.dev.constants.Constants;
import com.mx.spring.dev.exception.MxExceptionUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.web.mapper.ISecurityUserMapper;
import com.mx.spring.security.web.service.ISecuritySpecialUserService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

/**
 * 特殊账号服务实现。
 * <p>
 * 密码为随机值（不可用于密码登录），默认密码状态置为已修改，避免被"未改默认密码"拦截。
 */
@Service
@RequiredArgsConstructor
public class SecuritySpecialUserServiceImpl implements ISecuritySpecialUserService {

    /**
     * 自动生成的用户名前缀
     */
    private static final String DEFAULT_USER_NAME_PREFIX = "sso_";

    /**
     * 默认显示名
     */
    private static final String DEFAULT_REAL_NAME = "系统账号";

    /**
     * 创建人标识
     */
    private static final String SYSTEM_USER = "system";

    private final ISecurityUserMapper iSecurityUserMapper;

    private final MxSecurityConfig config;


    @Override
    @Transactional(rollbackFor = Exception.class)
    public MxResult create(String resourceId, String userName, String realName) {
        if (StringUtils.isBlank(resourceId)) {
            throw MxExceptionUtil.error("resourceId不能为空");
        }
        String client = config.getClient();
        if (iSecurityUserMapper.findSpecialByClientAndResourceId(client, resourceId) != null) {
            throw MxExceptionUtil.sameData("特殊账号");
        }
        if (StringUtils.isBlank(userName)) {
            // resource_id 最长32位，直接拼会超长，取摘要保证唯一且不超长
            userName = DEFAULT_USER_NAME_PREFIX + DigestUtil.md5Hex(resourceId).substring(0, 24);
        }
        if (StringUtils.isBlank(realName)) {
            realName = DEFAULT_REAL_NAME;
        }
        long now = System.currentTimeMillis();
        String salt = RandomUtil.randomString(6);
        String password = DigestUtil.md5Hex(Base64.encode((RandomUtil.randomString(16) + salt).getBytes(StandardCharsets.UTF_8)));
        SecurityUser user = SecurityUser.builder()
                .id(IdUtil.fastSimpleUUID())
                .resourceId(resourceId)
                .client(client)
                .userName(userName)
                .realName(realName)
                .password(password)
                .salt(salt)
                .gender(0)
                .createUser(SYSTEM_USER)
                .createTime(now)
                .lastModifyUser(SYSTEM_USER)
                .lastModifyTime(now)
                .disableStatus(Constants.BOOL_FALSE)
                .founder(Constants.BOOL_FALSE)
                .accountType(Constants.BOOL_TRUE)
                .defaultPasswordStatus(Constants.BOOL_TRUE)
                .loginErrorCount(0)
                .loginLockStatus(Constants.BOOL_FALSE)
                .loginLockStartTime(0L)
                .loginLockEndTime(0L)
                .build();
        MxExceptionUtil.assertAffected(iSecurityUserMapper.insert(user));
        return MxResult.ok();
    }

    @Override
    public SecurityUser get(String resourceId) {
        if (StringUtils.isBlank(resourceId)) {
            return null;
        }
        return iSecurityUserMapper.findSpecialByClientAndResourceId(config.getClient(), resourceId);
    }

    @Override
    public MxResult delete(String resourceId) {
        SecurityUser user = get(resourceId);
        if (user != null) {
            iSecurityUserMapper.deleteById(user.getId());
        }
        return MxResult.ok();
    }
}
