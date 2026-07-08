package com.mx.spring.security.web.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.vo.SecurityPermissionSelectVO;
import com.mx.spring.security.web.service.ISecurityPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@MxRestController
@RequestMapping("/permission")
@RequiredArgsConstructor
public class SecurityPermissionController {

    private final ISecurityPermissionService iPermissionService;


    /**
     * 权限列表
     *
     * @return
     * @throws Exception
     */
    @RequestMapping("/select")
    public List<SecurityPermissionSelectVO> select() {
        return iPermissionService.select();
    }

}
