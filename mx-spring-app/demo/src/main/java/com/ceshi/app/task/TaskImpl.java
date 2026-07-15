package com.ceshi.app.task;

import com.mx.spring.task.core.IMxJobConfigProvider;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 * @Author: xujianpeng.
 * @Date 2026/7/15.
 * @Time: 13:52.
 * @Description:
 */
@Component
public class TaskImpl implements IMxJobConfigProvider {

    private static final Map<String,String> CONFIG_MAP = new HashMap<>();

    static {
        CONFIG_MAP.put("demoTask","*/10 * * * * ?");
    }
    @Override
    public String getCron(String jobName) {
        System.out.println("自定义配置"+jobName);
        return CONFIG_MAP.get(jobName);
    }
}
