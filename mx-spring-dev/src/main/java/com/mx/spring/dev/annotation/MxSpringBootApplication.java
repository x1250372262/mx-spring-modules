package com.mx.spring.dev.annotation;

import com.mx.spring.dev.config.MxBaseScanConfig;
import com.mx.spring.dev.startup.MxStartupInfoPrinter;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Import;

import java.lang.annotation.*;

/**
 * 组合注解：@SpringBootApplication + 框架扫描 + 启动信息打印
 * <p>
 * 如需追加自定义扫描包，直接在类上加 @ComponentScan / @MapperScan 即可，不会冲突。
 *
 * @author mengxiang
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Inherited
@SpringBootApplication
@Import({MxStartupInfoPrinter.class, MxBaseScanConfig.class})
public @interface MxSpringBootApplication {
}
