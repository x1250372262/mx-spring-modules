package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.bean.SecurityMenuBean;
import com.mx.spring.security.base.vo.SecurityMenuListVO;
import com.mx.spring.security.base.vo.SecurityMenuNavVO;
import com.mx.spring.security.base.vo.SecurityMenuVO;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityMenuService {

    /**
     * 左侧导航栏
     *
     * @return
     * @throws Exception
     */
    List<SecurityMenuNavVO> nav();

    /**
     * 左侧导航栏数据
     *
     * @param userId
     * @param permissionList
     * @param isFounder
     * @return
     * @throws Exception
     */
    List<SecurityMenuNavVO> navList(String userId, List<String> permissionList, boolean isFounder);

    /**
     * 菜单列表
     *
     * @return
     * @throws Exception
     */
    List<SecurityMenuListVO> list();

    /**
     * 添加菜单
     *
     * @param menuBean
     * @return
     * @throws Exception
     */
    void create(SecurityMenuBean menuBean);

    /**
     * 修改菜单
     *
     * @param id
     * @param menuBean
     * @return
     * @throws Exception
     */
    void update(String id, SecurityMenuBean menuBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    SecurityMenuVO detail(String id);

    /**
     * 删除菜单
     *
     * @param id
     * @return
     * @throws Exception
     */
    void delete(String id);

}
