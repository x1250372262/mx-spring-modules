package com.ceshi.app.mapper;

import com.ceshi.app.model.SecurityUser;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import org.apache.ibatis.annotations.Mapper;

/**
 * mx_security_user Mapper
 *
 * @author mx-maven-plugin
 * @date 2026/07/02
 */
@Mapper
public interface ISecurityUserTestMapper extends MxBaseMapper<SecurityUser> {

}
