package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.bean.SecurityMenuBean;
import com.mx.spring.security.base.vo.SecurityMenuNavVO;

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
    MxResult nav();

    /**
     * 左侧导航栏数据
     *
     * @param userId
     * @param permissionList
     * @param fullPermission 是否全量权限（总管理员或特殊账号）
     * @return
     * @throws Exception
     */
    List<SecurityMenuNavVO> navList(String userId, List<String> permissionList, boolean fullPermission);

    /**
     * 菜单列表
     *
     * @return
     * @throws Exception
     */
    MxResult list();

    /**
     * 添加菜单
     *
     * @param menuBean
     * @return
     * @throws Exception
     */
    MxResult create(SecurityMenuBean menuBean);

    /**
     * 修改菜单
     *
     * @param id
     * @param menuBean
     * @return
     * @throws Exception
     */
    MxResult update(String id, SecurityMenuBean menuBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult detail(String id);

    /**
     * 删除菜单
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult delete(String id);

}
