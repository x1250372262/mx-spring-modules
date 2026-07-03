package com.mx.spring.netty.config;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ReflectUtil;
import com.mx.spring.netty.heart.AbstractHeartBeatHandler;
import com.mx.spring.netty.heart.DefaultServerHeartImpl;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class RuntimeServerConfig extends RuntimeBaseConfig {

    private String name;
    private String host;
    private Integer port;

    public static RuntimeServerConfig buildFrom(String name, NettyServerConfig.ServerConfig serverConfig, IOptionConfig optionConfig, IHandlerConfig handlerConfig) {
        RuntimeServerConfig sc = new RuntimeServerConfig();
        sc.setName(name);
        sc.setHost(serverConfig.getHost());
        sc.setPort(serverConfig.getPort());
        sc.setOptionConfig(optionConfig);
        String heartBeatTime = serverConfig.getHeartBeatTime();
        if (StringUtils.isNotBlank(heartBeatTime) && StringUtils.isNotBlank(serverConfig.getHeartBeatClass())) {
            String[] heartBeatTimeArr = heartBeatTime.split("\\|");
            if (heartBeatTimeArr.length == 3) {
                sc.setReaderIdleTime(Convert.toInt(heartBeatTimeArr[0]));
                sc.setWriterIdleTime(Convert.toInt(heartBeatTimeArr[1]));
                sc.setAllIdleTime(Convert.toInt(heartBeatTimeArr[2]));
                AbstractHeartBeatHandler heartBeatHandler = ReflectUtil.newInstance(serverConfig.getHeartBeatClass());
                if (heartBeatHandler == null) {
                    heartBeatHandler = new DefaultServerHeartImpl();
                }
                sc.setHeartHandler(heartBeatHandler);
            }
        }
        sc.setHandlerConfig(handlerConfig);
        return sc;
    }

}
