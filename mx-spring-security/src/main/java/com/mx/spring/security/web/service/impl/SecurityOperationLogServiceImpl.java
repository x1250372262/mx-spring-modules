package com.mx.spring.security.web.service.impl;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.exception.MxExceptionUtil;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.jdbc.mybatis.plus.page.PageHelper;
import com.mx.spring.security.SaUtil;
import com.mx.spring.security.base.annotation.OperationLog;
import com.mx.spring.security.base.config.MxSecurityConfig;
import com.mx.spring.security.base.enums.OperationType;
import com.mx.spring.security.base.enums.ResourceType;
import com.mx.spring.security.base.model.SecurityOperationLog;
import com.mx.spring.security.base.vo.SecurityOperationLogListVO;
import com.mx.spring.security.base.vo.SecurityOperationLogVO;
import com.mx.spring.security.handler.IResourceHandler;
import com.mx.spring.security.web.mapper.ISecurityOperationLogMapper;
import com.mx.spring.security.web.service.ISecurityOperationLogService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.List;

import static com.mx.spring.security.base.constant.PermissionConstant.LOG_OPERATION_LOG_DELETE_TITLE_I18N_KEY;
import static com.mx.spring.security.base.constant.PermissionConstant.LOG_OPERATION_LOG_DELETE_TITLE_MSG;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@Service
@RequiredArgsConstructor
public class SecurityOperationLogServiceImpl implements ISecurityOperationLogService {

    private final ISecurityOperationLogMapper iSecurityOperationLogMapper;

    private final MxSecurityConfig config;

    private final IResourceHandler resourceHandler;

    private final SaUtil saUtil;

    @Override
    public Pages<SecurityOperationLogListVO> list(String title, Long startTime, Long endTime, PageBean pageBean) {
        String resourceId = StringUtils.defaultIfBlank(resourceHandler.buildResourceId(ResourceType.LOG, saUtil.loginId()), config.getClient());
        Page<SecurityOperationLog> resultSet = iSecurityOperationLogMapper.findAll(resourceId, config.getClient(), title, startTime, endTime, PageHelper.in(pageBean));
        return PageHelper.out(resultSet, SecurityOperationLogListVO::new);
    }

    @Override
    public SecurityOperationLogVO detail(String id) {
        return iSecurityOperationLogMapper.selectVoById(id, SecurityOperationLogVO::new);
    }

    @Override
    @OperationLog(operationType = OperationType.DELETE, title = LOG_OPERATION_LOG_DELETE_TITLE_MSG, i18nKey = LOG_OPERATION_LOG_DELETE_TITLE_I18N_KEY)
    public void delete(String[] ids) {
        MxExceptionUtil.assertAffected(iSecurityOperationLogMapper.deleteByIds(List.of(ids)));
    }
}
