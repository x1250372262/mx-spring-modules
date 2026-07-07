package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.dev.exception.MxException;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityUserRole;
import com.mx.spring.security.base.vo.SecurityUserPermissionVO;
import com.mx.spring.security.base.vo.SecurityUserRoleVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:05.
 * @Description: 2021/10/22 15:14:05 生成 SecurityUserRoleMapper
 */
@Mapper
public interface ISecurityUserRoleMapper extends MxBaseMapper<SecurityUserRole> {

    @Override
    default SFunction<SecurityUserRole, ?> pkField() {
        return SecurityUserRole::getId;
    }

    /**
     * 根据roleid批量删除
     *
     * @param roleIds
     * @return
     * @throws Exception
     */
    default int deleteByRoleIds(List<String> roleIds) {
        return delete(lambdaQuery().in(SecurityUserRole::getRoleId, roleIds));
    }


    /**
     * 根据条件查询
     *
     * @param userId
     * @param roleId
     * @param client
     * @return
     * @throws Exception
     */
    default SecurityUserRole findByUserIdAndRoleIdAndClient(String userId, String roleId, String client){
        return selectOne(lambdaQuery().eq(SecurityUserRole::getUserId, userId).eq(SecurityUserRole::getRoleId, roleId).eq(SecurityUserRole::getClient, client));
    }


    /**
     * 获取用户角色列表
     *
     * @param userId
     * @param client
     * @param page
     * @return
     * @throws MxException
     */
    Page<SecurityUserRoleVO> roleList(@Param("userId") String userId,@Param("client") String client,Page<SecurityUserRoleVO> page) throws MxException;

    /**
     * 获取用户权限列表
     *
     * @param userId
     * @param client
     * @return
     * @throws MxException
     */
    List<SecurityUserPermissionVO> permissionList(@Param("userId") String userId,@Param("client") String client) throws MxException;
}