package com.mx.spring.excel.listener;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.excel.bean.ErrorInfo;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.event.AnalysisEventListener;
import org.apache.fesod.sheet.exception.ExcelDataConvertException;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * @Description: 分批处理读取监听器，适用于大数据量导入场景。
 * <p>每积累指定数量的数据后回调一次消费函数，避免一次性加载所有数据导致 OOM。</p>
 * <pre>{@code
 * // 使用示例：每 5000 条批量入库
 * ExcelUtil.readStream(inputStream, UserVO.class, batch -> {
 *     userService.saveBatch(batch);
 * }, 5000);
 * }</pre>
 */
@Slf4j
public class BatchReadListener<T> extends AnalysisEventListener<T> {

    private final Consumer<List<T>> consumer;
    private final int batchSize;
    private List<T> currentBatch;

    @Getter
    private final List<ErrorInfo> errors = new ArrayList<>();

    /**
     * 总处理数据计数
     */
    @Getter
    private int totalCount = 0;

    /**
     * 最大错误记录数
     */
    private final int maxErrorCount;

    public BatchReadListener(Consumer<List<T>> consumer, int batchSize) {
        this(consumer, batchSize, 1000);
    }

    public BatchReadListener(Consumer<List<T>> consumer, int batchSize, int maxErrorCount) {
        this.consumer = consumer;
        this.batchSize = batchSize;
        this.maxErrorCount = maxErrorCount;
        this.currentBatch = new ArrayList<>(batchSize);
    }

    @Override
    public void invoke(T item, AnalysisContext context) {
        currentBatch.add(item);
        if (currentBatch.size() >= batchSize) {
            consumer.accept(currentBatch);
            totalCount += currentBatch.size();
            log.debug("批量处理 {} 条数据，累计 {} 条", currentBatch.size(), totalCount);
            currentBatch = new ArrayList<>(batchSize);
        }
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        // 处理最后一批不足 batchSize 的数据
        if (!currentBatch.isEmpty()) {
            consumer.accept(currentBatch);
            totalCount += currentBatch.size();
        }
        log.debug("Excel 流式读取完成，共 {} 条数据，{} 条转换错误", totalCount, errors.size());
    }

    @Override
    public void onException(Exception e, AnalysisContext context) {
        if (e instanceof ExcelDataConvertException ex) {
            if (errors.size() < maxErrorCount) {
                String cellData = ex.getCellData() != null ? ex.getCellData().toString() : "";
                errors.add(new ErrorInfo(
                        ex.getRowIndex() + 1,
                        ex.getColumnIndex(),
                        StrUtil.format("第{}行第{}列数据转换失败: {}", ex.getRowIndex() + 1, ex.getColumnIndex() + 1, cellData),
                        cellData));
            }
        } else {
            log.error("Excel 读取异常", e);
        }
    }
}
