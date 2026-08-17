package com.ceshi.app.queue;

import com.ceshi.app.mapper.IOrderMapper;
import com.ceshi.app.mapper.IProductMapper;
import com.ceshi.app.mapper.IStationCmdRecordMapper;
import com.ceshi.app.model.Order;
import com.ceshi.app.model.Product;
import com.ceshi.app.model.StationCmdRecord;
import com.mx.spring.dev.support.queue.GenericBatcher;
import com.mx.spring.dev.support.queue.QueueMessage;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Batcher 配置：按存储类型各一个，sink 内部按 entityType 路由分发
 * @author mengxiang
 */
@Configuration
@RequiredArgsConstructor
public class BatcherConfig {

    private static final Logger log = LoggerFactory.getLogger(BatcherConfig.class);

    private final IOrderMapper orderMapper;
    private final IProductMapper productMapper;
    private final IStationCmdRecordMapper stationCmdRecordMapper;

    /**
     * MySQL 批次器：处理 Order、Product 的新增和修改
     * batchSize=10，避免事务过长
     */
    @Bean("mysqlBatcher")
    public GenericBatcher<QueueMessage<?>> mysqlBatcher() {
        GenericBatcher<QueueMessage<?>> batcher = new GenericBatcher<>("mysql", 5000, 10, 2000, batch -> {
            // 按 entityType 分组
            Map<String, List<QueueMessage<?>>> grouped = batch.stream()
                    .collect(Collectors.groupingBy(QueueMessage::getAlias));

            grouped.forEach((entityType, messages) -> {
                switch (entityType) {
                    case "order" -> handleOrder(messages);
                    case "product" -> handleProduct(messages);
                    default -> log.warn("[mysql] 未知 entityType: {}", entityType);
                }
            });
        });
        batcher.start();
        return batcher;
    }

    /**
     * ClickHouse 批次器：处理 StationCmdRecord 的新增
     * batchSize=500，发挥列存批量写入优势
     */
    @Bean("ckBatcher")
    public GenericBatcher<QueueMessage<?>> ckBatcher() {
        GenericBatcher<QueueMessage<?>> batcher = new GenericBatcher<>("clickhouse", 50000, 500, 2000, batch -> {
            Map<String, List<QueueMessage<?>>> grouped = batch.stream()
                    .collect(Collectors.groupingBy(QueueMessage::getAlias));

            grouped.forEach((entityType, messages) -> {
                switch (entityType) {
                    case "stationCmdRecord" -> handleStationCmdRecord(messages);
                    default -> log.warn("[clickhouse] 未知 entityType: {}", entityType);
                }
            });
        });
        batcher.start();
        return batcher;
    }

    // ==================== MySQL 落盘逻辑 ====================

    private void handleOrder(List<QueueMessage<?>> messages) {
        List<Order> inserts = messages.stream()
                .filter(m -> m.getAction() == QueueMessage.Action.INSERT)
                .map(m -> (Order) m.getEntity())
                .toList();
        if (!inserts.isEmpty()) {
            orderMapper.insertBatch(inserts);
            log.debug("[mysql] 批量新增 Order: {} 条", inserts.size());
        }

        messages.stream()
                .filter(m -> m.getAction() == QueueMessage.Action.UPDATE)
                .map(m -> (Order) m.getEntity())
                .forEach(orderMapper::updateById);
    }

    private void handleProduct(List<QueueMessage<?>> messages) {
        List<Product> inserts = messages.stream()
                .filter(m -> m.getAction() == QueueMessage.Action.INSERT)
                .map(m -> (Product) m.getEntity())
                .toList();
        if (!inserts.isEmpty()) {
            productMapper.insertBatch(inserts);
            log.debug("[mysql] 批量新增 Product: {} 条", inserts.size());
        }

        messages.stream()
                .filter(m -> m.getAction() == QueueMessage.Action.UPDATE)
                .map(m -> (Product) m.getEntity())
                .forEach(productMapper::updateById);
    }

    // ==================== ClickHouse 落盘逻辑 ====================

    private void handleStationCmdRecord(List<QueueMessage<?>> messages) {
        List<StationCmdRecord> inserts = messages.stream()
                .filter(m -> m.getAction() == QueueMessage.Action.INSERT)
                .map(m -> (StationCmdRecord) m.getEntity())
                .toList();
        if (!inserts.isEmpty()) {
            stationCmdRecordMapper.insertBatch(inserts);
            log.debug("[clickhouse] 批量新增 StationCmdRecord: {} 条", inserts.size());
        }
    }
}
