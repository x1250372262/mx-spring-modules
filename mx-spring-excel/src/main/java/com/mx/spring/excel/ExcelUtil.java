package com.mx.spring.excel;

import com.mx.spring.excel.bean.ErrorInfo;
import com.mx.spring.excel.bean.ResultBean;
import com.mx.spring.excel.bean.SheetData;
import com.mx.spring.excel.listener.BatchReadListener;
import com.mx.spring.excel.listener.DefaultReadListener;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.apache.fesod.sheet.ExcelWriter;
import org.apache.fesod.sheet.FesodSheet;
import org.apache.fesod.sheet.converters.Converter;
import org.apache.fesod.sheet.read.builder.ExcelReaderBuilder;
import org.apache.fesod.sheet.write.builder.ExcelWriterBuilder;
import org.apache.fesod.sheet.write.builder.ExcelWriterSheetBuilder;
import org.apache.fesod.sheet.write.metadata.WriteSheet;

import java.io.File;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author xujianpeng
 * @Description: Excel 统一工具类，基于 Apache Fesod 封装常用读写操作。
 * <p>支持功能：</p>
 * <ul>
 *   <li>简单读取（导入）→ ResultBean</li>
 *   <li>流式大批量读取（回调处理每批数据，避免 OOM）</li>
 *   <li>简单写入（导出到文件）</li>
 *   <li>浏览器下载导出（写入 HttpServletResponse）</li>
 *   <li>多 Sheet 导出</li>
 *   <li>模板填充导出</li>
 * </ul>
 * <pre>{@code
 * // 1. 简单导入
 * ResultBean<UserVO> result = ExcelUtil.read(file, UserVO.class);
 *
 * // 2. 流式大批量导入
 * ExcelUtil.readStream(inputStream, UserVO.class, batch -> {
 *     userService.saveBatch(batch);
 * }, 5000);
 *
 * // 3. 导出到文件
 * ExcelUtil.write("output.xlsx", UserVO.class, dataList);
 *
 * // 4. 浏览器下载
 * ExcelUtil.writeResponse(response, "用户列表.xlsx", UserVO.class, dataList);
 *
 * // 5. 多 Sheet 导出
 * ExcelUtil.writeMultiSheet("report.xlsx", List.of(
 *     new SheetData<>("用户列表", UserVO.class, userList),
 *     new SheetData<>("订单列表", OrderVO.class, orderList)
 * ));
 * }</pre>
 */
@Slf4j
public class ExcelUtil {

    // ==================== 读取（导入） ====================

    /**
     * 简单读取 Excel 文件（MultipartFile 场景）
     *
     * @param fileStream  文件输入流
     * @param clazz 数据映射类
     * @return 包含数据和错误信息的结果对象
     */
    public static <T> ResultBean<T> read(InputStream fileStream, Class<T> clazz) {
        return read(fileStream, clazz, null);
    }

    /**
     * 简单读取 Excel 文件，支持自定义转换器
     *
     * @param fileStream 文件输入流
     * @param clazz      数据映射类
     * @param converter  自定义转换器（可为 null）
     * @return 包含数据和错误信息的结果对象
     */
    public static <T> ResultBean<T> read(InputStream fileStream, Class<T> clazz, Converter<?> converter) {
        DefaultReadListener<T> listener = new DefaultReadListener<>();
        ExcelReaderBuilder builder = FesodSheet.read(fileStream, clazz, listener);
        if (converter != null) {
            builder.registerConverter(converter);
        }
        builder.sheet().doRead();
        return listener.getResultBean();
    }

    /**
     * 流式大批量读取，每积累 batchSize 条数据后回调一次 consumer。
     * <p>适用于大数据量导入场景，避免一次性加载所有数据导致 OOM。</p>
     *
     * @param fileStream 文件输入流
     * @param clazz      数据映射类
     * @param consumer   每批数据的消费函数
     * @param batchSize  每批数据量
     * @return 错误信息列表
     */
    public static <T> List<ErrorInfo> readStream(InputStream fileStream, Class<T> clazz,
                                                  Consumer<List<T>> consumer, int batchSize) {
        return readStream(fileStream, clazz, consumer, batchSize, null);
    }

    /**
     * 流式大批量读取，支持自定义转换器
     *
     * @param fileStream 文件输入流
     * @param clazz      数据映射类
     * @param consumer   每批数据的消费函数
     * @param batchSize  每批数据量
     * @param converter  自定义转换器（可为 null）
     * @return 错误信息列表
     */
    public static <T> List<ErrorInfo> readStream(InputStream fileStream, Class<T> clazz,
                                                  Consumer<List<T>> consumer, int batchSize,
                                                  Converter<?> converter) {
        BatchReadListener<T> listener = new BatchReadListener<>(consumer, batchSize);
        ExcelReaderBuilder builder = FesodSheet.read(fileStream, clazz, listener);
        if (converter != null) {
            builder.registerConverter(converter);
        }
        builder.sheet().doRead();
        return listener.getErrors();
    }

    // ==================== 写入（导出） ====================

    /**
     * 简单写入 Excel 文件
     *
     * @param filePath 文件路径
     * @param clazz    数据映射类
     * @param data     数据集合
     */
    public static <T> void write(String filePath, Class<T> clazz, Collection<T> data) {
        write(filePath, clazz, data, null, null);
    }

    /**
     * 写入 Excel 文件，支持自定义 Sheet 名称
     *
     * @param filePath  文件路径
     * @param clazz     数据映射类
     * @param data      数据集合
     * @param sheetName Sheet 名称（可为 null，默认 "Sheet1"）
     */
    public static <T> void write(String filePath, Class<T> clazz, Collection<T> data, String sheetName) {
        write(filePath, clazz, data, sheetName, null);
    }

    /**
     * 写入 Excel 文件，支持自定义 Sheet 名称和转换器
     *
     * @param filePath  文件路径
     * @param clazz     数据映射类
     * @param data      数据集合
     * @param sheetName Sheet 名称（可为 null）
     * @param converter 自定义转换器（可为 null）
     */
    public static <T> void write(String filePath, Class<T> clazz, Collection<T> data,
                                  String sheetName, Converter<?> converter) {
        ExcelWriterBuilder builder = FesodSheet.write(filePath, clazz);
        if (converter != null) {
            builder.registerConverter(converter);
        }
        builder.sheet(sheetName != null ? sheetName : "Sheet1").doWrite(data);
        log.debug("Excel 写入完成: {}, 共 {} 条数据", filePath, data.size());
    }

    /**
     * 写入 Excel 到输出流
     *
     * @param outputStream 输出流
     * @param clazz        数据映射类
     * @param data         数据集合
     * @param sheetName    Sheet 名称
     */
    public static <T> void write(OutputStream outputStream, Class<T> clazz, Collection<T> data, String sheetName) {
        FesodSheet.write(outputStream, clazz).sheet(sheetName != null ? sheetName : "Sheet1").doWrite(data);
    }

    /**
     * 浏览器下载导出 Excel
     *
     * @param response HttpServletResponse
     * @param fileName 文件名（如 "用户列表.xlsx"）
     * @param clazz    数据映射类
     * @param data     数据集合
     */
    public static <T> void writeResponse(HttpServletResponse response, String fileName,
                                          Class<T> clazz, Collection<T> data) {
        writeResponse(response, fileName, clazz, data, null, null);
    }

    /**
     * 浏览器下载导出 Excel，支持自定义 Sheet 名称
     *
     * @param response  HttpServletResponse
     * @param fileName  文件名
     * @param clazz     数据映射类
     * @param data      数据集合
     * @param sheetName Sheet 名称（可为 null）
     */
    public static <T> void writeResponse(HttpServletResponse response, String fileName,
                                          Class<T> clazz, Collection<T> data, String sheetName) {
        writeResponse(response, fileName, clazz, data, sheetName, null);
    }

    /**
     * 浏览器下载导出 Excel，支持自定义 Sheet 名称和转换器
     *
     * @param response  HttpServletResponse
     * @param fileName  文件名
     * @param clazz     数据映射类
     * @param data      数据集合
     * @param sheetName Sheet 名称（可为 null）
     * @param converter 自定义转换器（可为 null）
     */
    public static <T> void writeResponse(HttpServletResponse response, String fileName,
                                          Class<T> clazz, Collection<T> data,
                                          String sheetName, Converter<?> converter) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName + ";filename*=UTF-8''" + encodedFileName);

            ExcelWriterBuilder builder = FesodSheet.write(response.getOutputStream(), clazz);
            if (converter != null) {
                builder.registerConverter(converter);
            }
            builder.sheet(sheetName != null ? sheetName : "Sheet1").doWrite(data);
            log.debug("Excel 浏览器下载导出完成: {}, 共 {} 条数据", fileName, data.size());
        } catch (Exception e) {
            log.error("Excel 导出失败", e);
            throw new RuntimeException("Excel 导出失败: " + e.getMessage(), e);
        }
    }

    // ==================== 多 Sheet 导出 ====================

    /**
     * 多 Sheet 导出到文件
     *
     * @param filePath  文件路径
     * @param sheetDataList Sheet 数据列表
     */
    public static void writeMultiSheet(String filePath, List<SheetData<?>> sheetDataList) {
        if (sheetDataList == null || sheetDataList.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据列表不能为空");
        }
        // 使用第一个 Sheet 的 head 作为全局 head
        SheetData<?> first = sheetDataList.get(0);
        ExcelWriter excelWriter = FesodSheet.write(filePath, first.getHead()).build();
        try {
            for (int i = 0; i < sheetDataList.size(); i++) {
                SheetData<?> sheetData = sheetDataList.get(i);
                WriteSheet writeSheet = new ExcelWriterSheetBuilder(excelWriter)
                        .sheetNo(i).sheetName(sheetData.getSheetName()).head(sheetData.getHead()).build();
                excelWriter.write(sheetData.getData(), writeSheet);
            }
        } finally {
            excelWriter.finish();
        }
        log.debug("Excel 多 Sheet 导出完成: {}, 共 {} 个 Sheet", filePath, sheetDataList.size());
    }

    /**
     * 多 Sheet 导出到浏览器下载
     *
     * @param response      HttpServletResponse
     * @param fileName      文件名
     * @param sheetDataList Sheet 数据列表
     */
    public static void writeMultiSheetResponse(HttpServletResponse response, String fileName,
                                                List<SheetData<?>> sheetDataList) {
        if (sheetDataList == null || sheetDataList.isEmpty()) {
            throw new IllegalArgumentException("Sheet 数据列表不能为空");
        }
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName + ";filename*=UTF-8''" + encodedFileName);

            SheetData<?> first = sheetDataList.getFirst();
            ExcelWriter excelWriter = FesodSheet.write(response.getOutputStream(), first.getHead()).build();
            try {
                for (int i = 0; i < sheetDataList.size(); i++) {
                    SheetData<?> sheetData = sheetDataList.get(i);
                    WriteSheet writeSheet = new ExcelWriterSheetBuilder(excelWriter)
                            .sheetNo(i).sheetName(sheetData.getSheetName()).head(sheetData.getHead()).build();
                    excelWriter.write(sheetData.getData(), writeSheet);
                }
            } finally {
                excelWriter.finish();
            }
            log.debug("Excel 多 Sheet 浏览器导出完成: {}, 共 {} 个 Sheet", fileName, sheetDataList.size());
        } catch (Exception e) {
            log.error("Excel 多 Sheet 导出失败", e);
            throw new RuntimeException("Excel 导出失败: " + e.getMessage(), e);
        }
    }

    // ==================== 模板填充导出 ====================

    /**
     * 模板填充导出到文件
     *
     * @param templatePath 模板文件路径
     * @param outputPath   输出文件路径
     * @param data         填充数据（Map 或 POJO）
     */
    public static void writeByTemplate(String templatePath, String outputPath, Object data) {
        FesodSheet.write(outputPath)
                .withTemplate(new File(templatePath))
                .sheet()
                .doFill(data);
        log.debug("Excel 模板填充导出完成: {}", outputPath);
    }

    /**
     * 模板填充导出到浏览器下载
     *
     * @param response   HttpServletResponse
     * @param fileName   文件名
     * @param templateStream 模板输入流
     * @param data       填充数据
     */
    public static void writeByTemplateResponse(HttpServletResponse response, String fileName,
                                                InputStream templateStream, Object data) {
        try {
            response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
            response.setCharacterEncoding("utf-8");
            String encodedFileName = URLEncoder.encode(fileName, StandardCharsets.UTF_8).replaceAll("\\+", "%20");
            response.setHeader("Content-Disposition", "attachment;filename=" + encodedFileName + ";filename*=UTF-8''" + encodedFileName);

            FesodSheet.write(response.getOutputStream())
                    .withTemplate(templateStream)
                    .sheet()
                    .doFill(data);
            log.debug("Excel 模板填充浏览器导出完成: {}", fileName);
        } catch (Exception e) {
            log.error("Excel 模板导出失败", e);
            throw new RuntimeException("Excel 导出失败: " + e.getMessage(), e);
        }
    }
}
