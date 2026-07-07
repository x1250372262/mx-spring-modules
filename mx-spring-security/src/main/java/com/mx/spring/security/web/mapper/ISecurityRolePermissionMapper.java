package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityRolePermission;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:06.
 * @Description: 2021/10/22 15:14:06 生成 SecurityRolePermissionMapper
 */
@Mapper
public interface ISecurityRolePermissionMapper extends MxBaseMapper<SecurityRolePermission> {

    @Override
    default SFunction<SecurityRolePermission, ?> pkField() {
        return SecurityRolePermission::getId;
    }

    /**
     * 查询所有
     *
     * @param client
     * @param roleId
     * @return
     * @throws Exception
     */
    default List<SecurityRolePermission> findAll(String client, String roleId) {
        return selectList(lambdaQuery().eq(SecurityRolePermission::getRoleId, roleId).eq(SecurityRolePermission::getClient, client));
    }


    /**
     * 按条件删除
     *
     * @param client
     * @param roleId
     * @throws Exception
     */
    default int deleteByClientAndRoleIdAndResourceId(String client, String roleId) {
        return delete(lambdaQuery().eq(SecurityRolePermission::getRoleId, roleId).eq(SecurityRolePermission::getClient, client));
    }


}