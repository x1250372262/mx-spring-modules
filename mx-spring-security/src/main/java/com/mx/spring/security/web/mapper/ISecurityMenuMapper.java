package com.mx.spring.security.web.mapper;

import com.baomidou.mybatisplus.core.toolkit.support.SFunction;
import com.mx.spring.jdbc.mybatis.plus.MxBaseMapper;
import com.mx.spring.security.base.model.SecurityMenu;
import com.mx.spring.security.base.vo.SecurityMenuNavVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * @Author: mx-maven-plugin.
 * @Date: 2021/10/22.
 * @Time: 15:14:05.
 * @Description: 2021/10/22 15:14:05 生成 SecurityMenuMapper
 */
@Mapper
public interface ISecurityMenuMapper extends MxBaseMapper<SecurityMenu> {

    @Override
    default SFunction<SecurityMenu, ?> pkField() {
        return SecurityMenu::getId;
    }

    /**
     * 根据类型和客户端获取
     *
     * @param type
     * @param hideStatus
     * @param client
     * @return
     */
    List<SecurityMenuNavVO> findAll(@Param("type") Integer type, @Param("hideStatus") Integer hideStatus, @Param("client") String client);


    /**
     * 根据父id查询
     *
     * @param parentId
     * @return
     * @throws Exception
     */
    default SecurityMenu findByParentId(String parentId,List<SFunction<SecurityMenu,?>> fields) {
        return selectOne(lambdaQuery().eq(SecurityMenu::getParentId, parentId).select(fields));
    }
}