package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.bean.SecurityUserBean;
import com.mx.spring.security.base.model.SecurityUser;
import com.mx.spring.security.base.vo.SecurityUserListVO;
import com.mx.spring.security.base.vo.SecurityUserRoleVO;
import com.mx.spring.security.base.vo.SecurityUserVO;

import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityUserService {


    /**
     * 人员列表
     *
     * @param userName
     * @param realName
     * @param disableStatus
     * @param pageBean
     * @return
     * @throws Exception
     */
    Pages<SecurityUserListVO> list(String userName, String realName, Integer disableStatus, PageBean pageBean);

    /**
     * 下拉选
     * @param disableStatus
     * @return
     * @throws Exception
     */
    List<SecurityUser> select(Integer disableStatus);

    /**
     * 添加角色
     *
     * @param password
     * @param securityUserBean
     * @return
     * @throws Exception
     */
    void create(String password, SecurityUserBean securityUserBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    SecurityUserVO detail(String id);


    /**
     * 修改状态
     *
     * @param id
     * @param lastModifyTime
     * @param status
     * @return
     * @throws Exception
     */
    void status(String id, Long lastModifyTime, Integer status);

    /**
     * 解锁
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    void unlock(String id, Long lastModifyTime);

    /**
     * 重置密码
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    void resetPassword(String id, Long lastModifyTime);

    /**
     * 人员权限列表
     *
     * @param userId
     * @param pageBean
     * @return
     * @throws Exception
     */
    Pages<SecurityUserRoleVO> roleList(String userId, PageBean pageBean);

    /**
     * 添加人员角色
     *
     * @param userId
     * @param roleId
     * @return
     * @throws Exception
     */
    void roleCreate(String userId, String roleId);

    /**
     * 删除人员角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    void roleDelete(String[] ids);
}
