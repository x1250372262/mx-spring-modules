package com.ceshi.app.controller;

import com.mx.spring.dev.annotation.MxRestController;
import com.mx.spring.dev.result.MxResult;
import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import com.mx.spring.security.base.annotation.NoLogin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: 全局异常处理
 */
@MxRestController
@RequestMapping("/i18n")
@NoLogin
@RequiredArgsConstructor
@Slf4j
public class I18nController {


    @GetMapping("/test")
    public MxResult test(@NotBlank(message = "名称不能为空")
                         @Size(max = 6)
                         @I18n({@I18nKey(key = "name.not.empty", targetClass = NotBlank.class),
                                 @I18nKey(key = "name.size.chang", targetClass = Size.class)})
                         String name,
                         @NotNull(message = "年龄不能为空")
                         @I18n({@I18nKey(key = "age.not.empty", targetClass = NotNull.class)})
                         Integer age,
                         @NotEmpty(message = "ids不能为空")
                         @I18n({@I18nKey(key = "ids.not.empty", targetClass = NotEmpty.class)})
                         @RequestParam(value = "ids[]", required = false) String[] ids) {
        log.info(name, age, ids);
        return MxResult.ok();
    }


    @GetMapping("/test1")
    public MxResult test(@NotBlank(message = "名称不能为空")
                         @Size(max = 6)
                         @I18n({@I18nKey(key = "name.not.empty", targetClass = NotBlank.class),
                                 @I18nKey(key = "name.size.chang", targetClass = Size.class)})
                         String name,
                         @NotNull(message = "年龄不能为空")
                         Integer age) {
        log.info(name, age);
        return MxResult.ok();
    }


    @GetMapping("/test2")
    public MxResult test2(@NotBlank(message = "名称不能为空")
                         @Size(max = 6)
                         @I18n({@I18nKey(key = "name.not.empty", targetClass = NotBlank.class),
                                 @I18nKey(key = "name.size.chang", targetClass = Size.class)})
                         String name,
                         @NotNull(message = "年龄不能为空")
                         @I18n({@I18nKey(key = "age.not.empty", targetClass = NotNull.class)})
                         Integer age,
                         @NotEmpty(message = "ids不能为空")
                         @I18n({@I18nKey(key = "ids.not.empty", targetClass = NotEmpty.class)})
                         @RequestParam(value = "ids[]", required = false) String[] ids) {
        log.info(name, age, ids);
        return MxResult.ok();
    }

    @GetMapping("/test3")
    public MxResult test(
                          @NotNull(message = "年龄不能为空")
                          @I18n({@I18nKey(key = "age.not.empty", targetClass = NotNull.class)})
                          Integer age,
                          @NotBlank(message = "名称不能为空")
                          @Size(max = 6)
                          @I18n({@I18nKey(key = "name.not.empty", targetClass = NotBlank.class),
                                  @I18nKey(key = "name.size.chang", targetClass = Size.class)})
                          String name,
                          @NotEmpty(message = "ids不能为空")
                          @I18n({@I18nKey(key = "ids.not.empty", targetClass = NotEmpty.class)})
                          @RequestParam(value = "ids[]", required = false) String[] ids) {
        log.info(name, age, ids);
        return MxResult.ok();
    }


}
