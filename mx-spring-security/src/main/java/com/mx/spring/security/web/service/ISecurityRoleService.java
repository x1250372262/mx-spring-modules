package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.json.JSONObject;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.bean.SecurityRoleBean;
import com.mx.spring.security.base.model.SecurityRole;
import com.mx.spring.security.base.vo.SecurityRoleVO;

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
    Pages<SecurityRole> list(String name, PageBean pageBean);

    /**
     * 添加角色
     *
     * @param roleBean
     * @return
     * @throws Exception
     */
    void create(SecurityRoleBean roleBean);

    /**
     * 修改角色
     *
     * @param id
     * @param lastModifyTime
     * @param roleBean
     * @return
     * @throws Exception
     */
    void update(String id, Long lastModifyTime, SecurityRoleBean roleBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    SecurityRoleVO detail(String id);

    /**
     * 删除角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    void delete(String[] ids);

    /**
     * 角色权限列表
     *
     * @param id
     * @return
     * @throws Exception
     */
    JSONObject permissionList(String id);

    /**
     * 角色权限绑定
     *
     * @param id
     * @param permissions
     * @return
     * @throws Exception
     */
    void permissionBind(String id, String[] permissions);
}
