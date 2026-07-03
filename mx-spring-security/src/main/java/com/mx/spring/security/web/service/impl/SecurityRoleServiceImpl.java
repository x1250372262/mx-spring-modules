package com.mx.spring.security.web.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.bean.SecurityRoleBean;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.base.model.SecurityPermission;
import com.mx.spring.security.base.model.SecurityRole;
import com.mx.spring.security.base.model.SecurityRolePermission;
import com.mx.spring.security.base.vo.SecurityRoleVO;
import com.mx.spring.security.handler.IResourceHandler;
import com.mx.spring.security.web.mapper.ISecurityPermissionMapper;
import com.mx.spring.security.web.mapper.ISecurityRoleMapper;
import com.mx.spring.security.web.mapper.ISecurityRolePermissionMapper;
import com.mx.spring.security.web.mapper.ISecurityUserRoleMapper;
import com.mx.spring.security.web.service.ISecurityRoleService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static com.mx.spring.security.base.constant.PermissionConstant.*;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityRoleServiceImpl implements ISecurityRoleService {

    private final ISecurityRoleMapper iSecurityRoleMapper;
    private final ISecurityUserRoleMapper iSecurityUserRoleMapper;
    private final ISecurityRolePermissionMapper iSecurityRolePermissionMapper;
    private final ISecurityPermissionMapper iSecurityPermissionMapper;
    private final MxSecurityConfig config;
    private final IResourceHandler resourceHandler;
    private final SaUtil saUtil;

    @Override
    public MxResult list(String name, PageBean pageBean) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.ROLE, saUtil.loginId()), config.getClient());
        Page<SecurityRole> resultSet = iSecurityRoleMapper.findAll(resourceId, config.getClient(), name, PageHelper.in(pageBean));
        return MxResult.ok().data(PageHelper.out(resultSet));
    }

    @Override
    @OperationLog(operationType = OperationType.CREATE, title = LOG_ROLE_CREATE_TITLE_MSG, i18nKey = LOG_ROLE_CREATE_TITLE_I18N_KEY)
    public MxResult create(SecurityRoleBean roleBean) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.ROLE, saUtil.loginId()), config.getClient());
        SecurityRole role = iSecurityRoleMapper.findByClientAndResourceIdAndName(resourceId, config.getClient(), roleBean.getName());
        if (role != null) {
            return MxResult.sameName();
        }
        role = BeanUtil.copy(roleBean, SecurityRole::new);
        role.setId(IdUtil.fastSimpleUUID());
        role.setClient(config.getClient());
        role.setResourceId(resourceId);
        role.setCreateTime(System.currentTimeMillis());
        role.setCreateUser(saUtil.loginId());
        role.setLastModifyTime(System.currentTimeMillis());
        role.setLastModifyUser(saUtil.loginId());
        int result = iSecurityRoleMapper.insert(role);
        return MxResult.result(result);
    }

    @Override
    @OperationLog(operationType = OperationType.UPDATE, title = LOG_ROLE_UPDATE_TITLE_MSG, i18nKey = LOG_ROLE_UPDATE_TITLE_I18N_KEY)
    public MxResult update(String id, Long lastModifyTime, SecurityRoleBean roleBean) throws Exception {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.ROLE, saUtil.loginId()), config.getClient());
        SecurityRole role = iSecurityRoleMapper.findByClientAndResourceIdAndNameNotId(id, resourceId, config.getClient(), roleBean.getName());
        if (role != null) {
            return MxResult.sameName();
        }
        role = iSecurityRoleMapper.selectById(id);
        if (role == null) {
            return MxResult.noData();
        }
        if (MxResult.checkVersion(role.getLastModifyTime(), lastModifyTime)) {
            return MxResult.noVersion();
        }
        role = BeanUtil.duplicate(roleBean, role);
        role.setLastModifyTime(System.currentTimeMillis());
        role.setLastModifyUser(saUtil.loginId());
        int result = iSecurityRoleMapper.update(role, List.of(SecurityRole::getName,SecurityRole::getRemark,SecurityRole::getLastModifyTime,SecurityRole::getLastModifyUser));
        return MxResult.result(result);
    }

    @Override
    public MxResult detail(String id) throws Exception {
        return MxResult.ok().data(iSecurityRoleMapper.selectVoById(id, SecurityRoleVO::new));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OperationLog(operationType = OperationType.DELETE, title = LOG_ROLE_DELETE_TITLE_MSG, i18nKey = LOG_ROLE_DELETE_TITLE_I18N_KEY)
    public MxResult delete(String[] ids) throws Exception {
        List<String> idList = Arrays.asList(ids);
        iSecurityUserRoleMapper.deleteByRoleIds(idList);
        return MxResult.result(iSecurityRoleMapper.deleteByIds(idList));
    }

    @Override
    public MxResult permissionList(String id) throws Exception {
        JSONObject jsonObject = new JSONObject();
        SecurityRole role = iSecurityRoleMapper.selectById(id);
        if (role == null) {
            return MxResult.noData();
        }
        List<SecurityRolePermission> resultSet = iSecurityRolePermissionMapper.findAll(config.getClient(), id);
        if (CollUtil.isNotEmpty(resultSet)) {
            String[] selectRoles = new String[resultSet.size()];
            for (int i = 0; i < resultSet.size(); i++) {
                selectRoles[i] = resultSet.get(i).getPermissionCode();
            }
            jsonObject.put("permissions", selectRoles);
        }
        return MxResult.ok().data(jsonObject);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    @OperationLog(operationType = OperationType.OTHER, title = LOG_ROLE_PERMISSION_BIND_TITLE_MSG, i18nKey = LOG_ROLE_PERMISSION_BIND_TITLE_I18N_KEY)
    public MxResult permissionBind(String id, String[] permissions) throws Exception {
        SecurityRole role = iSecurityRoleMapper.selectById(id);
        if (role == null) {
            return MxResult.noData();
        }
        iSecurityRolePermissionMapper.deleteByClientAndRoleIdAndResourceId(config.getClient(), id);
        List<SecurityPermission> permissionList = iSecurityPermissionMapper.findAll(config.getClient());
        if (permissions != null && permissions.length > 0) {
            List<SecurityRolePermission> rolePermissions = new ArrayList<>();
            for (String permissionCode : permissions) {
                Optional<SecurityPermission> optional = permissionList.stream().filter(p -> p.getPermissionCode().equals(permissionCode)).findFirst();
                if (optional.isEmpty()) {
                    continue;
                }
                SecurityPermission permission = optional.get();
                SecurityRolePermission rolePermission = SecurityRolePermission.builder()
                        .id(IdUtil.fastSimpleUUID())
                        .roleId(id)
                        .client(config.getClient())
                        .permissonId(permission.getId())
                        .createTime(System.currentTimeMillis())
                        .groupName(permission.getGroupName())
                        .permissionName(permission.getPermissionName())
                        .permissionCode(permission.getPermissionCode())
                        .build();
                rolePermissions.add(rolePermission);
            }
            if (CollUtil.isNotEmpty(rolePermissions)) {
                iSecurityRolePermissionMapper.insertBatch(rolePermissions);
            }
        }
        return MxResult.ok();
    }
}
