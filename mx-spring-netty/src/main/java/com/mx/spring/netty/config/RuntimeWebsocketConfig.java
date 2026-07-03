package com.mx.spring.netty.config;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ReflectUtil;
import com.mx.spring.netty.heart.AbstractHeartBeatHandler;
import com.mx.spring.netty.heart.DefaultWebsocketHeartImpl;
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
public class RuntimeWebsocketConfig extends RuntimeBaseConfig {

    private String name;

    private Integer port;

    /**
     * websocket请求路径前缀 默认/websocket
     */
    private String mapping;


    public static RuntimeWebsocketConfig buildFrom(NettyWebsocketConfig websocketConfig, IOptionConfig optionConfig, IHandlerConfig handlerConfig) {
        RuntimeWebsocketConfig sc = new RuntimeWebsocketConfig();
        sc.setName(websocketConfig.getName());
        sc.setPort(websocketConfig.getPort());
        sc.setMapping(websocketConfig.getMapping());
        sc.setOptionConfig(optionConfig);
        String heartBeatTime = websocketConfig.getHeartBeatTime();
        if (StringUtils.isNotBlank(heartBeatTime) && StringUtils.isNotBlank(websocketConfig.getHeartBeatClass())) {
            String[] heartBeatTimeArr = heartBeatTime.split("\\|");
            if (heartBeatTimeArr.length == 3) {
                sc.setReaderIdleTime(Convert.toInt(heartBeatTimeArr[0]));
                sc.setWriterIdleTime(Convert.toInt(heartBeatTimeArr[1]));
                sc.setAllIdleTime(Convert.toInt(heartBeatTimeArr[2]));
                AbstractHeartBeatHandler heartBeatHandler = ReflectUtil.newInstance(websocketConfig.getHeartBeatClass());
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
