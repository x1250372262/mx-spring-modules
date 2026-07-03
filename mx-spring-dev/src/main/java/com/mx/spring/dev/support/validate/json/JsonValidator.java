package com.mx.spring.dev.support.validate.json;

import com.mx.spring.dev.support.json.JSON;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.apache.commons.lang3.StringUtils;

/**
 * @Author: mengxiang.
 * @Date 2026/06/26.
 * @Time: 12:00.
 * @Description: JSON 格式校验器
 */
public class JsonValidator implements ConstraintValidator<VJson, String> {

    private VJson.Type type;

    @Override
    public void initialize(VJson vJson) {
        this.type = vJson.type();
    }


    /**
     * 校验字符串是否为合法 JSON
     *
     * @param value   待校验字符串
     * @param context 校验上下文，可用于自定义错误信息
     * @return true = 合法 JSON 或为空，false = 非法 JSON
     */
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        // 非空校验交给 @NotBlank，本注解只校验内容
        if (StringUtils.isBlank(value)) {
            return true;
        }
        // 根据 JSON 类型进行不同的校验
        return switch (type) {
            case ANY -> JSON.isValid(value);
            case OBJECT -> JSON.isValidObject(value);
            case ARRAY -> JSON.isValidArray(value);
        };
    }

}
