package com.mx.spring.security.satoken.cache;

import cn.dev33.satoken.stp.StpInterface;
import com.mx.spring.security.SaUtil;
import lombok.RequiredArgsConstructor;

import java.util.List;


/**
 * @Author: mengxiang.
 * @Date 2025/04/24.
 * @Time: 11:00.
 * @Description:
 */
@RequiredArgsConstructor
public class DefaultStp implements StpInterface {

    private final SaUtil saUtil;


    @Override
    public List<String> getPermissionList(Object loginId, String loginType) {
        try {
            return saUtil.permissionList(loginId);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public List<String> getRoleList(Object loginId, String loginType) {
        return null;
    }
}
