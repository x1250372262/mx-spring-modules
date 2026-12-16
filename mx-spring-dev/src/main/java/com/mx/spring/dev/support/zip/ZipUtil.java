package com.mx.spring.dev.support.zip;

import cn.hutool.core.util.ReUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import net.lingala.zip4j.ZipFile;
import net.lingala.zip4j.exception.ZipException;
import net.lingala.zip4j.model.ZipParameters;
import net.lingala.zip4j.model.enums.AesKeyStrength;
import net.lingala.zip4j.model.enums.EncryptionMethod;
import org.springframework.util.FileSystemUtils;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.util.Collection;
import java.util.HexFormat;
import java.util.regex.Pattern;

/**
 * 加密压缩工具：只提供纯技术能力，不掺入任何业务格式。
 *
 * <p>能力：临时工作目录、密码学安全随机密码、通用文件摘要（MD5 / SHA-256）、
 * 流式 AES-256 / zipcrypto 加密打包、临时目录清理。</p>
 *
 * <p>校验清单的内容格式（标题、批次、统计范围、文案等）由业务方自行拼接——
 * 本类只负责算摘要，不写死任何业务字段，发什么内容都由调用方决定。</p>
 *
 * <p>依赖 zip4j（provided）：使用本类时请在业务模块自行引入 net.lingala.zip4j:zip4j。</p>
 *
 * @author mengxiang
 */
@Slf4j
public final class ZipUtil {

    private static final String LETTERS = "ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz";
    private static final String DIGITS = "23456789";
    private static final char[] PASSWORD_CHARS = (LETTERS + DIGITS).toCharArray();
    private static final int MIN_PASSWORD_LENGTH = 6;
    private static final String ENCRYPTION_AES = "aes256";
    private static final String ENCRYPTION_ZIP_CRYPTO = "zipcrypto";
    private static final Pattern PASSWORD_PATTERN = Pattern.compile("^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z0-9]{6,}$");
    private static final int MAX_PASSWORD_ATTEMPTS = 20;
    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
    private static final int BUFFER_SIZE = 8192;
    private static final HexFormat HEX_FORMAT = HexFormat.of();

    private ZipUtil() {
    }

    /**
     * 创建唯一临时工作目录：rootDir 为空时用系统临时目录
     *
     * @param rootDir 临时目录根路径，可为空
     * @param prefix  目录名前缀
     */
    public static Path createWorkDir(String rootDir, String prefix) throws IOException {
        Path root = StrUtil.isBlank(rootDir)
                ? Path.of(System.getProperty("java.io.tmpdir"))
                : Path.of(rootDir.trim());
        Files.createDirectories(root);
        return Files.createTempDirectory(root, StrUtil.blankToDefault(prefix, "zip") + "-");
    }

    /**
     * 生成解压密码：至少一位字母、一位数字，长度不短于 6 位（密码学安全随机源）
     */
    public static String randomPassword(int length) {
        int len = Math.max(MIN_PASSWORD_LENGTH, length);
        for (int i = 0; i < MAX_PASSWORD_ATTEMPTS; i++) {
            StringBuilder sb = new StringBuilder(len);
            for (int j = 0; j < len; j++) {
                sb.append(PASSWORD_CHARS[SECURE_RANDOM.nextInt(PASSWORD_CHARS.length)]);
            }
            String password = sb.toString();
            if (ReUtil.isMatch(PASSWORD_PATTERN, password)) {
                return password;
            }
        }
        throw new IllegalStateException("解压密码生成失败：连续 " + MAX_PASSWORD_ATTEMPTS + " 次未命中字母+数字组合");
    }

    /**
     * 计算文件摘要，流式读取不占内存
     *
     * @param file      目标文件
     * @param algorithm 摘要算法，如 MD5 / SHA-256（见 {@link MessageDigest} 支持列表）
     * @return 小写十六进制摘要
     */
    public static String digestHex(Path file, String algorithm) throws IOException {
        MessageDigest digest;
        try {
            digest = MessageDigest.getInstance(algorithm);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalArgumentException("不支持的摘要算法：" + algorithm, e);
        }
        try (InputStream in = Files.newInputStream(file)) {
            byte[] buf = new byte[BUFFER_SIZE];
            int n;
            while ((n = in.read(buf)) != -1) {
                digest.update(buf, 0, n);
            }
        }
        return HEX_FORMAT.formatHex(digest.digest());
    }

    /**
     * 计算文件 MD5（32 位小写）
     */
    public static String md5Hex(Path file) throws IOException {
        return digestHex(file, "MD5");
    }

    /**
     * 计算文件 SHA-256（64 位小写）
     */
    public static String sha256Hex(Path file) throws IOException {
        return digestHex(file, "SHA-256");
    }

    /**
     * 打包为加密 zip：zip4j 按文件流式写入磁盘，不整体加载内存
     *
     * @param zipPath    输出压缩包路径
     * @param files      待打包文件
     * @param password   压缩包密码
     * @param encryption 加密方式：zipcrypto（默认，系统自带解压可用）/ aes256
     */
    public static Path zip(Path zipPath, Collection<Path> files, String password, String encryption) throws IOException {
        Files.deleteIfExists(zipPath);
        try (ZipFile zipFile = new ZipFile(zipPath.toFile(), password.toCharArray())) {
            zipFile.setCharset(StandardCharsets.UTF_8);
            EncryptionMethod method = resolveEncryption(encryption);
            for (Path file : files) {
                ZipParameters parameters = new ZipParameters();
                parameters.setEncryptFiles(true);
                parameters.setEncryptionMethod(method);
                if (method == EncryptionMethod.AES) {
                    parameters.setAesKeyStrength(AesKeyStrength.KEY_STRENGTH_256);
                }
                try {
                    zipFile.addFile(file.toFile(), parameters);
                } catch (ZipException e) {
                    throw new IOException("附件打包失败：" + file.getFileName(), e);
                }
            }
        }
        return zipPath;
    }

    /**
     * 递归删除目录，失败只告警
     */
    public static void deleteQuietly(Path dir) {
        if (dir == null) {
            return;
        }
        try {
            if (!FileSystemUtils.deleteRecursively(dir)) {
                log.warn("临时文件未完全删除，请手工清理：{}", dir);
            }
        } catch (Exception e) {
            log.warn("临时文件删除失败，请手工清理：{}", dir, e);
        }
    }

    private static EncryptionMethod resolveEncryption(String encryption) {
        String value = StrUtil.trimToEmpty(encryption);
        if (ENCRYPTION_AES.equalsIgnoreCase(value)) {
            return EncryptionMethod.AES;
        }
        if (StrUtil.isNotBlank(value) && !ENCRYPTION_ZIP_CRYPTO.equalsIgnoreCase(value)) {
            log.warn("未知的压缩包加密方式 [{}]，已回退为 zipcrypto", encryption);
        }
        return EncryptionMethod.ZIP_STANDARD;
    }
}
