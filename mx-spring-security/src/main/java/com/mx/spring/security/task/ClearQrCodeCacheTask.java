package com.mx.spring.security.task;

import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.base.config.MxSecurityConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每天0点清空过期的扫码缓存key
 */
@Slf4j
@Component
@ConditionalOnExpression("${mx.security.scan-login.enabled:false} && ${mx.security.scan-login.open-clear-expire:false}")
@RequiredArgsConstructor
public class ClearQrCodeCacheTask {

    private final MxSecurityConfig config;

    private final AbstractScanLoginCacheStoreAdapter scanLoginCacheStoreAdapter;

    @Scheduled(cron = "0 0 0 * * ?")
    public void execute() {
        log.debug("0点清空过期的key");
        if (!config.getScanLogin().isOpenClearExpire()) {
            return;
        }
        long time = System.currentTimeMillis();
        scanLoginCacheStoreAdapter.clearCache(time);
    }
}
