package com.mx.spring.security.task;

import com.mx.spring.security.adapter.AbstractScanLoginCacheStoreAdapter;
import com.mx.spring.security.base.config.MxSecurityConfig;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

/**
 * 每天0点清空过期的扫码缓存key
 */
@Slf4j
@Component
@ConditionalOnProperty(prefix = "mx.security.scan-login", name = "open-clear-expire", havingValue = "true")
@RequiredArgsConstructor
public class ClearQrCodeCacheTask {

    private final MxSecurityConfig config;

    private final AbstractScanLoginCacheStoreAdapter scanLoginCacheStoreAdapter;

    @Scheduled(cron = "0 0 0 * * ?")
    public void execute() {
        log.debug("0点清空过期的key");
        if (!Boolean.TRUE.equals(config.getScanLogin().getOpenClearExpire())) {
            return;
        }
        long time = System.currentTimeMillis();
        scanLoginCacheStoreAdapter.clearCache(time);
    }
}
