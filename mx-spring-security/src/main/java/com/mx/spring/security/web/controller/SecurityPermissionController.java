package com.mx.spring.security.web.controller;

import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.web.service.ISecurityPermissionService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@RestController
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
    public MxResult select() throws Exception {
        return iPermissionService.select();
    }

}
