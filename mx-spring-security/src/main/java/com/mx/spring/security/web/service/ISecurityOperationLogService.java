package com.mx.spring.security.web.service;


import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.page.PageBean;
import com.mx.spring.dev.support.page.Pages;
import com.mx.spring.security.base.vo.SecurityOperationLogListVO;
import com.mx.spring.security.base.vo.SecurityOperationLogVO;

/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
public interface ISecurityOperationLogService {


    /**
     * 日志列表
     *
     * @param title
     * @param startTime
     * @param endTime
     * @param pageBean
     * @return
     * @throws Exception
     */
    Pages<SecurityOperationLogListVO> list(String title, Long startTime, Long endTime, PageBean pageBean);

    /**
     * 详情
     *
     * @param id
     * @return
     * @throws Exception
     */
    SecurityOperationLogVO detail(String id);

    /**
     * 删除日志
     *
     * @param ids
     * @return
     * @throws Exception
     */
    void delete(String[] ids);
}
