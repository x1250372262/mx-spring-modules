package com.mx.spring.security.handler;

import com.mx.spring.dev.exception.MxException;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.security.base.enums.ResourceType;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * @Author: mengxiang.
 * @create: 2021-10-27 15:03
 * @Description:
 */
public interface IUserHandler {

    /**
     * 添加用户之前
     *
     * @param params
     * @return
     * @throws MxException
     */
    MxResult<?> createBefore(Map<String, String> params) throws MxException;

    /**
     * 添加用户之后
     *
     * @param params
     * @return
     * @throws MxException
     */
    MxResult<?> createAfter(Map<String, String> params) throws MxException;

    /**
     * 构建resourceId
     *
     * @param resourceType
     * @return
     * @throws MxException
     */
    String buildResourceId(ResourceType resourceType) throws MxException;

    @Component
    class DefaultUserHandler implements IUserHandler {


        @Override
        public MxResult<?> createBefore(Map<String, String> params) throws MxException {
            return MxResult.ok();
        }

        @Override
        public MxResult<?> createAfter(Map<String, String> params) throws MxException {
            return MxResult.ok();
        }

        @Override
        public String buildResourceId(ResourceType resourceType) throws MxException {
            return null;
        }
    }

}
