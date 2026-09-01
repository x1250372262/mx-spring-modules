package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.security.base.bean.SecurityUserBean;
import com.mx.spring.security.base.vo.SecurityUserVO;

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
    MxResult list(String userName, String realName, Integer disableStatus, PageBean pageBean);

    /**
     * 下拉选
     *
     * @param disableStatus
     * @return
     * @throws Exception
     */
    MxResult select(Integer disableStatus);

    /**
     * 添加角色
     *
     * @param password
     * @param securityUserBean
     * @return
     * @throws Exception
     */
    MxResult create(String password, SecurityUserBean securityUserBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    MxResult detail(String id);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    SecurityUserVO detailInfo(String id);


    /**
     * 修改状态
     *
     * @param id
     * @param lastModifyTime
     * @param status
     * @return
     * @throws Exception
     */
    MxResult status(String id, Long lastModifyTime, Integer status);

    /**
     * 解锁
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    MxResult unlock(String id, Long lastModifyTime);

    /**
     * 重置密码
     *
     * @param id
     * @param lastModifyTime
     * @return
     * @throws Exception
     */
    MxResult resetPassword(String id, Long lastModifyTime);

    /**
     * 人员权限列表
     *
     * @param userId
     * @param pageBean
     * @return
     * @throws Exception
     */
    MxResult roleList(String userId, PageBean pageBean);

    /**
     * 添加人员角色
     *
     * @param userId
     * @param roleId
     * @return
     * @throws Exception
     */
    MxResult roleCreate(String userId, String roleId);

    /**
     * 删除人员角色
     *
     * @param ids
     * @return
     * @throws Exception
     */
    MxResult roleDelete(String[] ids);
}
