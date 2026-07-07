package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityRole;
import org.apache.commons.lang3.StringUtils;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:06.
 * @Description: 2021/10/22 15:14:06 生成 SecurityRoleMapper
 */
@Mapper
public interface ISecurityRoleMapper extends MxBaseMapper<SecurityRole> {

    @Override
    default SFunction<SecurityRole, ?> pkField() {
        return SecurityRole::getId;
    }

    /**
     * 查询所有
     *
     * @param resourceId
     * @param client
     * @param name
     * @param page
     * @return
     * @throws Exception
     */
    default Page<SecurityRole> findAll(String resourceId, String client, String name, Page<SecurityRole> page) {
        LambdaQueryWrapper<SecurityRole> queryWrapper = lambdaQuery()
                .eq(SecurityRole::getResourceId, resourceId)
                .eq(SecurityRole::getClient, client)
                .like(StringUtils.isNotBlank(name), SecurityRole::getName, name);
        return selectPage(page, queryWrapper);
    }

    /**
     * 根据 resourceId client name查询
     *
     * @param resourceId
     * @param client
     * @param name
     * @return
     * @throws Exception
     */
    default SecurityRole findByClientAndResourceIdAndName(String resourceId, String client, String name) {
        LambdaQueryWrapper<SecurityRole> queryWrapper = lambdaQuery()
                .eq(SecurityRole::getResourceId, resourceId)
                .eq(SecurityRole::getClient, client)
                .eq(SecurityRole::getName, name);
        return selectOne(queryWrapper);
    }

    /**
     * 根据 resourceId client name查询 排除id
     *
     * @param id
     * @param resourceId
     * @param client
     * @param name
     * @return
     * @throws Exception
     */
    default SecurityRole findByClientAndResourceIdAndNameNotId(String id, String resourceId, String client, String name) {
        LambdaQueryWrapper<SecurityRole> queryWrapper = lambdaQuery()
                .eq(SecurityRole::getResourceId, resourceId)
                .eq(SecurityRole::getClient, client)
                .eq(SecurityRole::getName, name)
                .ne(SecurityRole::getId, id);
        return selectOne(queryWrapper);
    }

}