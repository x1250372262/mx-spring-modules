package com.mx.maven.generator;

import cn.hutool.core.util.CharsetUtil;
import cn.hutool.core.util.StrUtil;
import com.mx.maven.util.PrintUtil;
import freemarker.template.Configuration;
import freemarker.template.Template;
import freemarker.template.TemplateExceptionHandler;
import lombok.extern.slf4j.Slf4j;
import org.apache.maven.plugin.AbstractMojo;

import java.io.*;
import java.nio.file.Files;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

import static com.mx.maven.constants.MapConstant.CREATE_TIME;
import static org.fusesource.jansi.Ansi.Color.YELLOW;

/**
 * 代码生成抽象基类
 *
 * @Author: mengxiang.
 * @create: 2021-09-30 09:21
 */
@Slf4j
public abstract class BaseGeneratorMojo extends AbstractMojo {

    protected final Configuration freemarkerConfig;

    public BaseGeneratorMojo() {
        freemarkerConfig = new Configuration(Configuration.VERSION_2_3_31);
        freemarkerConfig.setTemplateExceptionHandler(TemplateExceptionHandler.HTML_DEBUG_HANDLER);
        freemarkerConfig.setClassForTemplateLoading(getClass(), "/");
        freemarkerConfig.setDefaultEncoding(CharsetUtil.UTF_8);
    }

    public Map<String, Object> baseProp() {
        Map<String, Object> propMap = new HashMap<>();
        propMap.put(CREATE_TIME, new Date());
        return propMap;
    }

    protected void outJavaFile(String targetFileName, Map<String, Object> propMap,
                               String packageName, String templatePath) {
        outJavaFile(targetFileName, propMap, packageName, templatePath, null);
    }

    protected void outJavaFile(String targetFileName, Map<String, Object> propMap,
                               String packageName, String templatePath, String baseDir) {
        String projectRoot = baseDir != null ? baseDir : System.getProperty("user.dir");
        String src = projectRoot + File.separator + "src" + File.separator
                + "main" + File.separator + "java";
        File outputFile = new File(src,
                new File(packageName.replace(StrUtil.DOT, StrUtil.SLASH), targetFileName).getPath());
        writeFile(outputFile, propMap, templatePath);
    }

    protected void outResourceFile(String relativePath, String targetFileName,
                                   Map<String, Object> propMap, String templatePath) {
        outResourceFile(relativePath, targetFileName, propMap, templatePath, null);
    }

    protected void outResourceFile(String relativePath, String targetFileName,
                                   Map<String, Object> propMap, String templatePath, String baseDir) {
        String projectRoot = baseDir != null ? baseDir : System.getProperty("user.dir");
        String base = projectRoot + File.separator + "src" + File.separator
                + "main" + File.separator + "resources";
        File dir = new File(base, relativePath);
        if (!dir.exists() && !dir.mkdirs()) {
            log.error("无法创建目录: {}", dir);
            return;
        }
        File outputFile = new File(dir, targetFileName);
        writeFile(outputFile, propMap, templatePath);
    }

    private void writeFile(File outputFile, Map<String, Object> propMap, String templatePath) {
        try {
            File path = outputFile.getParentFile();
            if (path != null && !path.exists() && !path.mkdirs()) {
                throw new IOException("无法创建目录: " + path);
            }
            Template template = freemarkerConfig.getTemplate(templatePath);
            try (Writer writer = new BufferedWriter(new OutputStreamWriter(
                    Files.newOutputStream(outputFile.toPath()), freemarkerConfig.getDefaultEncoding()))) {
                template.process(propMap, writer);
            }
            PrintUtil.out(YELLOW, "输出: " + outputFile.getPath() + "\n");
        } catch (Exception e) {
            log.error("输出文件失败: {}", outputFile, e);
        }
    }
}
