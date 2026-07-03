package com.mx.spring.security.event;

import com.mx.spring.security.base.model.SecurityOperationLog;
import com.mx.spring.security.web.mapper.ISecurityOperationLogMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.context.event.EventListener;
import org.springframework.core.annotation.Order;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

/**
 * @Author: mengxiang.
 * @create: 2021-09-06 17:20
 * @Description:
 */
@Component
@RequiredArgsConstructor
public class OperationLogListener {

    private final ISecurityOperationLogMapper iSecurityOperationLogMapper;

    @Async
    @Order
    @EventListener(OperationLogEvent.class)
    public void saveSysLog(OperationLogEvent event) {
        SecurityOperationLog securityOperationLog = (SecurityOperationLog) event.getSource();
        if (securityOperationLog != null) {
            iSecurityOperationLogMapper.insert(securityOperationLog);
        }
    }
}
