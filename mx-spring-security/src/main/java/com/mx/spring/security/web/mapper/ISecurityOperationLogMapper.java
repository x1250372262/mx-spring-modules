package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityOperationLog;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:05.
 * @Description: 2021/10/22 15:14:05 生成 OperationLogMapper
 */
@Mapper
public interface ISecurityOperationLogMapper extends MxBaseMapper<SecurityOperationLog> {

    @Override
    default SFunction<SecurityOperationLog, ?> pkField() {
        return SecurityOperationLog::getId;
    }

    /**
     * 查询所有
     *
     * @param resourceId
     * @param client
     * @param title
     * @param startTime
     * @param endTime
     * @param page
     * @return
     * @throws Exception
     */
    default Page<SecurityOperationLog> findAll(String resourceId, String client, String title, Long startTime, Long endTime, Page<SecurityOperationLog> page) {
        LambdaQueryWrapper<SecurityOperationLog> wrapper = lambdaQuery()
                .eq(SecurityOperationLog::getResourceId, resourceId)
                .eq(SecurityOperationLog::getClient, client)
                .like(StringUtils.isNotBlank(title), SecurityOperationLog::getTitle, title)
                .ge(startTime != null, SecurityOperationLog::getCreateTime, startTime)
                .le(endTime != null, SecurityOperationLog::getCreateTime, endTime)
                .orderByDesc(SecurityOperationLog::getCreateTime);
        return selectPage(page, wrapper);
    }


}