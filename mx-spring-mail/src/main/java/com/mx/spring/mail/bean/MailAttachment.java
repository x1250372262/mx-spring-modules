package com.mx.spring.mail.bean;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.InputStreamSource;

import java.io.File;

/**
 * 邮件附件：支持内存字节与任意 InputStreamSource（classpath、磁盘、网络流等）
 *
 * @author mengxiang
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class MailAttachment {

    /**
     * 附件名，为空时默认 attachment
     */
    private String fileName;
    /**
     * 内存字节，优先级高于 source
     */
    private byte[] bytes;
    /**
     * 流式附件，与 bytes 二选一
     */
    private InputStreamSource source;

    public static MailAttachment of(String fileName, byte[] bytes) {
        return builder().fileName(fileName).bytes(bytes).build();
    }

    public static MailAttachment of(String fileName, InputStreamSource source) {
        return builder().fileName(fileName).source(source).build();
    }

    /**
     * 磁盘文件，附件名取文件名
     */
    public static MailAttachment of(File file) {
        return of(file.getName(), new FileSystemResource(file));
    }

    /**
     * 磁盘文件，自定义附件名
     */
    public static MailAttachment of(String fileName, File file) {
        return of(fileName, new FileSystemResource(file));
    }
}
