package com.mx.spring.security.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.jdbc.mybatis.plus.Mp;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.base.model.SecurityPermission;
import com.mx.spring.security.base.vo.SecurityUserPermissionVO;
import com.mx.spring.security.handler.Handler;
import com.mx.spring.security.handler.IUserHandler;
import com.mx.spring.security.mapper.ISecurityPermissionMapper;
import com.mx.spring.security.mapper.ISecurityUserRoleMapper;
import com.mx.spring.security.service.ISecurityUserRoleService;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @create: 2021-09-04 16:02
 * @Description:
 */
@Service
public class SecurityUserRoleServiceImpl implements ISecurityUserRoleService {

    @Autowired
    private ISecurityUserRoleMapper iSecurityUserRoleMapper;
    @Autowired
    private ISecurityPermissionMapper iSecurityPermissionMapper;
    @Autowired
    private SaUtil saUtils;

    @Autowired
    private MxSecurityConfig config;
    private final IUserHandler userHandler = Handler.userHandler();

    @Override
    public List<String> securityUserPermissionList(String securityUserId, String token) throws MxException {
        String resourceId = StringUtils.defaultIfBlank(userHandler.buildResourceId(ResourceType.USER),config.getClient());
        List<String> permissionList = new ArrayList<>();
        if (saUtils.isFounder(securityUserId, token)) {
            LambdaQueryWrapper<SecurityPermission> queryWrapper = Mp.lqw(SecurityPermission.init())
                    .eq(SecurityPermission::getResourceId,resourceId)
                    .eq(SecurityPermission::getClient,config.getClient());
            List<SecurityPermission> permissions = iSecurityPermissionMapper.selectList(queryWrapper);
            if (CollUtil.isNotEmpty(permissions)) {
                permissions.forEach(permission -> permissionList.add(permission.getPermissionCode()));
            }
        } else {
            List<SecurityUserPermissionVO> securityUserPermissionVOList = iSecurityUserRoleMapper.permissionList(securityUserId,config.getClient(),resourceId);
            if (CollUtil.isNotEmpty(securityUserPermissionVOList)) {
                securityUserPermissionVOList.forEach(securityUserPermissionVO -> permissionList.add(securityUserPermissionVO.getPermissionCode()));
            }
        }
        return permissionList;
    }
}
