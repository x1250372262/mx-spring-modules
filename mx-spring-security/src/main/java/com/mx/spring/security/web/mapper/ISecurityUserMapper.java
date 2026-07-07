package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecurityUserListVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:05.
 * @Description: 2021/10/22 15:14:05 生成 SecurityUserMapper
 */
@Mapper
public interface ISecurityUserMapper extends MxBaseMapper<SecurityUser> {

    @Override
    default SFunction<SecurityUser, ?> pkField() {
        return SecurityUser::getId;
    }

    //默认方法区
    default SecurityUser findByUserNameAndClient(String userName, String client) {
        return selectOne(lambdaQuery().eq(SecurityUser::getUserName, userName).eq(SecurityUser::getClient, client));
    }

    /* * 根据条件查询
     *
     * @param userName
     * @param client
     * @param resourceId
     * @return
     * @throws Exception
     */
    default SecurityUser findByUserNameAndClientAndResourceId(String userName, String client, String resourceId) {
        return selectOne(lambdaQuery().eq(SecurityUser::getUserName, userName).eq(SecurityUser::getClient, client).eq(SecurityUser::getResourceId, resourceId));
    }

    default List<SecurityUser> findByDisableStatusAndClientAndResourceId(Integer disabledStatus,String client, String resourceId) {
        return selectList(lambdaQuery().eq(SecurityUser::getClient, client).eq(SecurityUser::getResourceId, resourceId).eq(disabledStatus != null , SecurityUser::getDisableStatus, disabledStatus));
    }

    //正常方法区

    /**
     * 获取用户列表
     *
     * @param userName
     * @param realName
     * @param disableStatus
     * @param client
     * @param resourceId
     * @param page
     * @return
     */
    Page<SecurityUserListVO> findAll(@Param("userName") String userName, @Param("realName") String realName, @Param("disableStatus") Integer disableStatus, @Param("client") String client, @Param("resourceId") String resourceId, Page<SecurityUserListVO> page);


}