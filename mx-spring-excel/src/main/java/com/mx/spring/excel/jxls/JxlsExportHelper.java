package com.mx.spring.excel.jxls;

import cn.hutool.core.io.FileUtil;
import jakarta.servlet.http.HttpServletResponse;
import org.apache.commons.jexl3.JexlBuilder;
import org.jxls.common.Context;
import org.jxls.expression.JexlExpressionEvaluator;
import org.jxls.transform.Transformer;
import org.jxls.transform.poi.PoiTransformer;
import org.jxls.util.JxlsHelper;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: Jxls 模板导出工具，链式调用。
 * <pre>{@code
 * // 单次导出到文件：
 * JxlsExportHelper.create("/templates/report.xlsx")
 *     .put("items", list)
 *     .put("title", "月报")
 *     .exportTo(new File("/output/report.xlsx"));
 *
 * // 导出到 HTTP 响应：
 * JxlsExportHelper.create("/templates/report.xlsx")
 *     .put("data", vo)
 *     .exportTo(response, "report.xlsx");
 *
 * // 批量导出为 zip：
 * JxlsExportHelper.create("/templates/report.xlsx")
 *     .batchAdd(data1)
 *     .batchAdd(data2)
 *     .exportZip(new File("/output/batch.zip"));
 *
 * // 注册自定义工具类（模板中通过 funcs:xxx() 调用）：
 * JxlsExportHelper.create("/templates/report.xlsx")
 *     .funcs(MyCustomFuncs.class)
 *     .put("items", list)
 *     .exportTo(outputStream);
 * }</pre>
 */
public class JxlsExportHelper {

    private static final String FUNCS_NAMESPACE = "funcs";

    private final String templatePath;
    private final Map<String, Object> data;
    private final List<Map<String, Object>> batchData;
    private Class<?> funcsClass;

    private JxlsExportHelper(String templatePath) {
        this.templatePath = templatePath;
        this.funcsClass = JxlsUtil.class;
        this.data = new LinkedHashMap<>();
        this.batchData = new ArrayList<>();
    }

    // ==================== 静态工厂 ====================

    public static JxlsExportHelper create(String templatePath) {
        return new JxlsExportHelper(templatePath);
    }

    // ==================== 配置 ====================

    private static void mkdirs(File dir) {
        if (dir != null && !dir.exists()) {
            FileUtil.mkdir(dir);
        }
    }

    private static String timeSuffix() {
        return LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
    }

    /**
     * 注册自定义工具类，模板中通过 {@code funcs:methodName(...)} 调用
     */
    public JxlsExportHelper funcs(Class<?> funcsClass) {
        this.funcsClass = funcsClass;
        return this;
    }

    /**
     * 添加单个数据项
     */
    public JxlsExportHelper put(String key, Object value) {
        this.data.put(key, value);
        return this;
    }

    // ==================== 导出 ====================

    /**
     * 批量添加所有数据项
     */
    public JxlsExportHelper putAll(Map<String, Object> map) {
        if (map != null) {
            this.data.putAll(map);
        }
        return this;
    }

    /**
     * 添加一个批次数据（用于批量导出）
     */
    public JxlsExportHelper batchAdd(Map<String, Object> data) {
        if (data != null && !data.isEmpty()) {
            this.batchData.add(new LinkedHashMap<>(data));
        }
        return this;
    }

    /**
     * 导出到输出流
     */
    public void exportTo(OutputStream os) throws Exception {
        doExport(ensureTemplateStream(), os, data);
    }

    /**
     * 导出到文件
     */
    public void exportTo(File file) throws Exception {
        mkdirs(file.getParentFile());
        try (OutputStream os = Files.newOutputStream(file.toPath())) {
            exportTo(os);
        }
    }

    // ==================== 批量导出 ====================

    /**
     * 导出到文件路径
     */
    public void exportTo(String filePath) throws Exception {
        exportTo(new File(filePath));
    }

    /**
     * 导出到 HTTP 响应（设置 Content-Type 和 Content-Disposition）
     */
    public void exportTo(HttpServletResponse response, String fileName) throws Exception {
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename=\"" + new String(fileName.getBytes(StandardCharsets.UTF_8), "ISO-8859-1") + "\"");
        exportTo(response.getOutputStream());
    }

    // ==================== 核心逻辑 ====================

    /**
     * 批量导出为 zip 文件
     */
    public void exportZip(File zipFile) throws Exception {
        mkdirs(zipFile.getParentFile());
        try (ZipOutputStream zos = new ZipOutputStream(Files.newOutputStream(zipFile.toPath()))) {
            for (int i = 0; i < batchData.size(); i++) {
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                doExport(ensureTemplateStream(), bos, batchData.get(i));
                zos.putNextEntry(new ZipEntry("sheet_" + (i + 1) + "_" + timeSuffix() + ".xlsx"));
                zos.write(bos.toByteArray());
                zos.closeEntry();
            }
        }
    }

    /**
     * 批量导出到指定目录，返回生成的文件列表
     */
    public List<File> exportBatchTo(File outputDir, String fileNamePrefix) throws Exception {
        mkdirs(outputDir);
        List<File> files = new ArrayList<>();
        for (int i = 0; i < batchData.size(); i++) {
            File outFile = new File(outputDir, fileNamePrefix + "_" + (i + 1) + "_" + timeSuffix() + ".xlsx");
            try (OutputStream os = Files.newOutputStream(outFile.toPath())) {
                doExport(ensureTemplateStream(), os, batchData.get(i));
            }
            files.add(outFile);
        }
        return files;
    }

    // ==================== 工具方法 ====================

    private void doExport(InputStream templateStream, OutputStream os, Map<String, Object> contextData) throws Exception {
        Context context = PoiTransformer.createInitialContext();
        if (contextData != null) {
            for (Map.Entry<String, Object> entry : contextData.entrySet()) {
                context.putVar(entry.getKey(), entry.getValue());
            }
        }

        JxlsHelper jxlsHelper = JxlsHelper.getInstance();
        Transformer transformer = jxlsHelper.createTransformer(templateStream, os);
        JexlExpressionEvaluator evaluator = (JexlExpressionEvaluator) transformer.getTransformationConfig().getExpressionEvaluator();
        evaluator.setJexlEngine(new JexlBuilder().namespaces(
                Collections.singletonMap(FUNCS_NAMESPACE, funcsClass.getDeclaredConstructor().newInstance())
        ).create());
        jxlsHelper.setUseFastFormulaProcessor(false).processTemplate(context, transformer);
    }

    private InputStream ensureTemplateStream() throws Exception {
        // 先尝试 classpath
        InputStream is = getClass().getResourceAsStream(templatePath);
        if (is != null) {
            return is;
        }
        // 再尝试文件系统
        File file = new File(templatePath);
        if (file.exists()) {
            return Files.newInputStream(file.toPath());
        }
        throw new FileNotFoundException("Jxls 模板未找到: " + templatePath + "（已检查 classpath 和文件系统）");
    }
}
