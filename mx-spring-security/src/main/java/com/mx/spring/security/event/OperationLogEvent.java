package com.mx.spring.security.event;

import com.mx.spring.dev.support.event.MxBaseEvent;
import com.mx.spring.security.base.model.SecurityOperationLog;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * @Author: mengxiang.
 * @create: 2021-09-06 17:20
 * @Description:
 */
@Data
@EqualsAndHashCode(callSuper = false)
public class OperationLogEvent extends MxBaseEvent {

    public final SecurityOperationLog securityOperationLog;

    public OperationLogEvent(Object object, SecurityOperationLog securityOperationLog) {
        super(object);
        this.securityOperationLog = securityOperationLog;
    }
}
