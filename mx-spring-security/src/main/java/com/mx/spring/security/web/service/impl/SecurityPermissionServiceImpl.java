package com.mx.spring.security.web.service.impl;


import cn.hutool.core.collection.CollUtil;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.I18nHelper;
import com.mx.spring.dev.util.BeanUtil;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.model.SecurityPermission;
import com.mx.spring.security.base.vo.SecurityPermissionSelectVO;
import com.mx.spring.security.base.vo.SecurityPermissionVO;
import com.mx.spring.security.web.mapper.ISecurityPermissionMapper;
import com.mx.spring.security.web.service.ISecurityPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityPermissionServiceImpl implements ISecurityPermissionService {

    private final ISecurityPermissionMapper iSecurityPermissionMapper;

    private final MxSecurityConfig mxSecurityConfig;

    private final SaUtil saUtil;

    @Override
    public MxResult select() throws Exception {
        List<SecurityPermissionSelectVO> permissionSelectVOList = new ArrayList<>();
        List<SecurityPermission> resultSet = iSecurityPermissionMapper.findAll(mxSecurityConfig.getClient());
        if (CollUtil.isNotEmpty(resultSet)) {
            return MxResult.ok().data(permissionSelectVOList);
        }
        Map<String, List<SecurityPermission>> permissionMap = resultSet.stream().collect(Collectors.groupingBy(SecurityPermission::getGroupName));
        for (Map.Entry<String, List<SecurityPermission>> entry : permissionMap.entrySet()) {
            SecurityPermissionSelectVO permissionGroupVO = new SecurityPermissionSelectVO();
            String groupName = entry.getValue().getFirst().getGroupName();
            String groupI18nKey = entry.getValue().getFirst().getGroupI18nKey();
            permissionGroupVO.setGroupName(I18nHelper.getMsg(groupI18nKey, groupName));
            List<SecurityPermissionVO> permissionVOList = BeanUtil.copyList(entry.getValue(), SecurityPermissionVO::new, (s, t) -> {
                t.setCode(s.getPermissionCode());
                t.setName(I18nHelper.getMsg(s.getPermissionI18nKey(), s.getPermissionName()));
            });
            permissionGroupVO.setPermissionVOList(permissionVOList);
            permissionSelectVOList.add(permissionGroupVO);
        }
        return MxResult.ok().data(permissionSelectVOList);
    }
}
