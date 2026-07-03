package com.mx.spring.excel;

import cn.hutool.core.util.StrUtil;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.context.AnalysisContext;
import com.alibaba.excel.event.AnalysisEventListener;
import com.alibaba.excel.exception.ExcelDataConvertException;
import com.mx.spring.excel.bean.ErrorInfo;
import com.mx.spring.excel.bean.ResultBean;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.multipart.MultipartFile;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Excel 导入工具，基于 EasyExcel。
 * <pre>{@code
 * // 在业务 Controller 中使用：
 * ResultBean<UserVO> result = ExcelImportUtil.read(file, UserVO.class);
 * if (!result.getErrorInfoList().isEmpty()) {
 *     // 处理转换错误
 * }
 * List<UserVO> users = result.getResultData();
 * }</pre>
 */
@Slf4j
public class ExcelImportUtil {

    public static <T> ResultBean<T> read(MultipartFile file, Class<T> clazz) throws Exception {
        return read(file.getInputStream(), clazz);

    }

    public static <T> ResultBean<T> read(InputStream is, Class<T> clazz) {
        ResultBean<T> result = new ResultBean<>();
        List<T> data = new ArrayList<>();
        List<ErrorInfo> errors = new ArrayList<>();

        EasyExcel.read(is, clazz, new AnalysisEventListener<T>() {
            @Override
            public void invoke(T item, AnalysisContext context) {
                data.add(item);
            }

            @Override
            public void doAfterAllAnalysed(AnalysisContext context) {
            }

            @Override
            public void onException(Exception e, AnalysisContext context) {
                if (e instanceof ExcelDataConvertException ex) {
                    String cellData = ex.getCellData() != null ? ex.getCellData().toString() : "";
                    errors.add(new ErrorInfo(
                            ex.getRowIndex() + 1,
                            ex.getColumnIndex(),
                            StrUtil.format("第{}行第{}列数据转换失败: {}", ex.getRowIndex() + 1, ex.getColumnIndex() + 1, cellData),
                            cellData));
                } else {
                    log.error("Excel 读取异常", e);
                }
            }

        }).sheet().doRead();

        result.setResultData(data);
        result.setErrorInfoList(errors);
        return result;
    }
}
