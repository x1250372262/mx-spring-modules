package com.mx.spring.security.web.mapper;

import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityUser;
import org.apache.ibatis.annotations.Mapper;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/9.
 * @Time: 14:16.
 * @Description:
 */
@Mapper
public interface ISecurityCommonMapper extends MxBaseMapper<SecurityUser> {
}
