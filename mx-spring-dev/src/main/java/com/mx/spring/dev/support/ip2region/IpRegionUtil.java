package com.mx.spring.dev.support.ip2region;

import cn.hutool.core.io.FileUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.lionsoul.ip2region.xdb.Searcher;
import org.lionsoul.ip2region.xdb.Version;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: ip地址解析工具类
 */
@Slf4j
public class IpRegionUtil {

    private static final Searcher SEARCHER;

    static {
        File tempFile = null;
        try (InputStream in = new ClassPathResource("META-INF/ip2region.xdb").getInputStream()) {
            tempFile = File.createTempFile("ip2region", ".xdb");
            FileUtil.writeFromStream(in, tempFile);
            SEARCHER = Searcher.newWithBuffer(Version.IPv4, Searcher.loadContentFromFile(tempFile.getAbsolutePath()));
            log.info("ip2region 初始化成功");
        } catch (IOException e) {
            throw new RuntimeException("初始化ip2region失败", e);
        } finally {
            if (tempFile != null && !tempFile.delete()) {
                tempFile.deleteOnExit();
            }
        }
    }

    public static IpRegionBean parse(String ip) {
        String region = parseStr(ip);
        String[] split = region.split("\\|");
        return new IpRegionBean(split[0], split[2], split[3], split[4]);
    }

    public static String parseStr(String ip) {
        return parseStr(ip, null);
    }

    public static String parseStr(String ip, String replace) {
        if (StringUtils.isBlank(ip)) {
            throw new IllegalArgumentException("ip不能为空");
        }
        try {
            String region = SEARCHER.search(ip);
            if (replace != null) {
                region = region.replaceAll("\\|", replace);
            }
            return region;
        } catch (Exception e) {
            throw new RuntimeException("地址获取失败", e);
        }
    }
}
