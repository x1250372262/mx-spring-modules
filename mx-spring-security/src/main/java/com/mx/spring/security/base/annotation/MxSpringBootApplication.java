package com.mx.spring.security.base.annotation;

import com.mx.spring.dev.startup.MxStartupInfoPrinter;
import com.mx.spring.security.base.config.MxBaseScanConfig;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Inherited;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 组合注解：@SpringBootApplication + 框架扫描 + 启动信息打印
 *
 * 如需追加自定义扫描包，直接在类上加 @ComponentScan / @MapperScan 即可，不会冲突。
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@SpringBootApplication
@Import({MxStartupInfoPrinter.class, MxBaseScanConfig.class})
public @interface MxSpringBootApplication {
}
