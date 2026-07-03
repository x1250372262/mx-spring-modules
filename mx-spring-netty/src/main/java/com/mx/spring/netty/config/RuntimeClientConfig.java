package com.mx.spring.netty.config;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ReflectUtil;
import com.mx.spring.netty.bean.ClientContext;
import com.mx.spring.netty.heart.AbstractHeartBeatHandler;
import com.mx.spring.netty.heart.DefaultWebsocketHeartImpl;
import io.netty.util.AttributeKey;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RuntimeClientConfig extends RuntimeBaseConfig {

    private String name;

    /**
     * 解析后的远程地址列表
     */
    private List<String> remoteAddressList;

    /**
     * 断线重连配置
     */
    private NettyClientConfig.ReconnectConfig reconnect = new NettyClientConfig.ReconnectConfig();

    public static final AttributeKey<ClientContext> CLIENT_CTX_KEY = AttributeKey.valueOf("CLIENT_CONTEXT");

    public static final String REMOTE_ADDRESS_KEY = "REMOTE_ADDRESS_KEY";


    /**
     * Spring Boot 会自动调用此 setter 注入 YAML 中的 remote-address 值
     * 我们在这里拦截并处理 '|' 分割逻辑
     */
    public void setRemoteAddress(String remoteAddressStr) {
        if (remoteAddressStr != null && !remoteAddressStr.isEmpty()) {
            this.remoteAddressList = Arrays.stream(remoteAddressStr.split("\\|"))
                    .map(String::trim) // 去除可能存在的空格
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toList());
        } else {
            this.remoteAddressList = Collections.emptyList();
        }
    }

    /**
     * 构建运行时客户端配置
     */
    public static RuntimeClientConfig buildFrom(String name,
                                                NettyClientConfig.ClientConfig clientConfig,
                                                IOptionConfig optionConfig,
                                                IHandlerConfig handlerConfig) {
        RuntimeClientConfig sc = new RuntimeClientConfig();
        sc.setName(name);
        sc.setReconnect(clientConfig.getReconnect());
        // 触发地址解析
        sc.setRemoteAddress(clientConfig.getRemoteAddress());
        sc.setOptionConfig(optionConfig);
        String heartBeatTime = clientConfig.getHeartBeatTime();
        if (StringUtils.isNotBlank(heartBeatTime) && StringUtils.isNotBlank(clientConfig.getHeartBeatClass())) {
            String[] heartBeatTimeArr = heartBeatTime.split("\\|");
            if (heartBeatTimeArr.length == 3) {
                sc.setReaderIdleTime(Convert.toInt(heartBeatTimeArr[0]));
                sc.setWriterIdleTime(Convert.toInt(heartBeatTimeArr[1]));
                sc.setAllIdleTime(Convert.toInt(heartBeatTimeArr[2]));
                AbstractHeartBeatHandler heartBeatHandler = ReflectUtil.newInstance(clientConfig.getHeartBeatClass());
                if (heartBeatHandler == null) {
                    heartBeatHandler = new DefaultWebsocketHeartImpl();
                }
                sc.setHeartHandler(heartBeatHandler);
            }
        }
        sc.setHandlerConfig(handlerConfig);

        return sc;
    }
}