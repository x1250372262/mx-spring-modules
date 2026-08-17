package com.mx.spring.excel.listener;

import cn.hutool.core.util.StrUtil;
import com.mx.spring.excel.bean.ErrorInfo;
import com.mx.spring.excel.bean.ResultBean;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.context.AnalysisContext;
import org.apache.fesod.sheet.event.AnalysisEventListener;
import org.apache.fesod.sheet.exception.ExcelDataConvertException;

import java.util.ArrayList;
import java.util.List;

/**
 * @Description: 默认读取监听器，收集所有数据和转换错误信息。
 * <p>适用于中小数据量的导入场景，读取完成后通过 getResultBean() 获取结果。</p>
 */
@Slf4j
public class DefaultReadListener<T> extends AnalysisEventListener<T> {

    @Getter
    private final ResultBean<T> resultBean = new ResultBean<>();
    private final List<T> data = new ArrayList<>();
    private final List<ErrorInfo> errors = new ArrayList<>();

    /**
     * 最大错误记录数，防止错误数据过多撑爆内存
     */
    private final int maxErrorCount;

    public DefaultReadListener() {
        this(1000);
    }

    public DefaultReadListener(int maxErrorCount) {
        this.maxErrorCount = maxErrorCount;
    }

    @Override
    public void invoke(T item, AnalysisContext context) {
        data.add(item);
    }

    @Override
    public void doAfterAllAnalysed(AnalysisContext context) {
        resultBean.setResultData(data);
        resultBean.setErrorInfoList(errors);
        log.debug("Excel 读取完成，共 {} 条数据，{} 条转换错误", data.size(), errors.size());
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
