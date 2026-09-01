package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.security.base.bean.SecurityRoleBean;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityRoleService {


    /**
     * 角色列表
     *
     * @param name
     * @param pageBean
     * @return
     * @throws Exception
     */
    MxResult list(String name, PageBean pageBean);

    /**
     * 添加角色
     *
     * @param roleBean
     * @return
     * @throws Exception
     */
    MxResult create(SecurityRoleBean roleBean);

    /**
     * 修改角色
     *
     * @param id
     * @param lastModifyTime
     * @param roleBean
     * @return
     * @throws Exception
     */
    MxResult update(String id, Long lastModifyTime, SecurityRoleBean roleBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult detail(String id);

    /**
     * 删除角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    MxResult delete(String[] ids);

    /**
     * 角色权限列表
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult permissionList(String id);

    /**
     * 角色权限绑定
     *
     * @param id
     * @param permissions
     * @return
     * @throws Exception
     */
    MxResult permissionBind(String id, String[] permissions);
}
