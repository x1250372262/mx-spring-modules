package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityPermission;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:15:28.
 * @Description: 2021/10/22 15:15:28 生成 SecurityPermissionMapper
 */
@Mapper
public interface ISecurityPermissionMapper extends MxBaseMapper<SecurityPermission> {

    @Override
    default SFunction<SecurityPermission, ?> pkField() {
        return SecurityPermission::getId;
    }

    /**
     * 查询所有
     *
     * @param client
     * @return
     * @throws Exception
     */
    default List<SecurityPermission> findAll(String client) {
        return selectList(lambdaQuery().eq(SecurityPermission::getClient, client));
    }
}