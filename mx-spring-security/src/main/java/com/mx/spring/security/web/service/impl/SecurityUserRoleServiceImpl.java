package com.mx.spring.security.web.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.model.SecurityPermission;
import com.mx.spring.security.base.vo.SecurityUserPermissionVO;
import com.mx.spring.security.web.mapper.ISecurityPermissionMapper;
import com.mx.spring.security.web.mapper.ISecurityUserRoleMapper;
import com.mx.spring.security.web.service.ISecurityUserRoleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityUserRoleServiceImpl implements ISecurityUserRoleService {

    private final ISecurityUserRoleMapper iSecurityUserRoleMapper;
    private final ISecurityPermissionMapper iSecurityPermissionMapper;
    private final MxSecurityConfig config;
    private final SaUtil saUtil;


    @Override
    public List<String> securityUserPermissionList(String securityUserId) throws Exception {
        List<String> permissionList = new ArrayList<>();
        if (saUtil.isFounder(securityUserId)) {
            List<SecurityPermission> resultSet = iSecurityPermissionMapper.findAll(config.getClient());
            if (CollUtil.isNotEmpty(resultSet)) {
                resultSet.forEach(permission -> permissionList.add(permission.getPermissionCode()));
            }
        } else {
            List<SecurityUserPermissionVO> resultSet = iSecurityUserRoleMapper.permissionList(securityUserId, config.getClient());
            if (CollUtil.isNotEmpty(resultSet)) {
                resultSet.forEach(securityUserPermissionVO -> permissionList.add(securityUserPermissionVO.getPermissionCode()));
            }
        }
        return permissionList;
    }
}
