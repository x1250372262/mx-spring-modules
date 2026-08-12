package com.mx.spring.dev.support.i18n.annotation;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * i18n key 映射元素，仅限 @I18n 内部使用。
 *
 * <pre>
 * @author mengxiang
 * @I18n({
 *     @I18nKey(constraint = "NotNull", key = "field.name.notNull"),
 *     @I18nKey(constraint = "Size", key = "field.name.size")
 * })
 * </pre>
 */
@Target({})
@Retention(RetentionPolicy.RUNTIME)
public @interface I18nKey {

    /**
     * i18n key
     */
    String key();

    /**
     * 验证注解类名
     */
    Class<?> targetClass();
}
