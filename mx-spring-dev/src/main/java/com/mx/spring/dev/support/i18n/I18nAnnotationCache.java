package com.mx.spring.dev.support.i18n;

import com.mx.spring.dev.support.i18n.annotation.I18n;
import com.mx.spring.dev.support.i18n.annotation.I18nKey;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ElementKind;
import jakarta.validation.Path;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.concurrent.ConcurrentHashMap;

/**
 * i18n key 缓存。首次查询反射一次写入 ConcurrentHashMap，后续纯 O(1) 查表。
 *
 * @author mengxiang
 */
public final class I18nAnnotationCache {

    private static final ConcurrentHashMap<String, String> CACHE = new ConcurrentHashMap<>();

    private static final String EMPTY = "";

    private I18nAnnotationCache() {
    }

    // ==================== 运行时查询（首次反射，后续缓存） ====================

    public static String getParamKey(ConstraintViolation<?> v) {
        String constraintName = v.getConstraintDescriptor().getAnnotation()
                .annotationType().getSimpleName();

        String methodName = null;
        int paramIndex = -1;
        Class<?>[] paramTypes = null;
        for (Path.Node node : v.getPropertyPath()) {
            if (node.getKind() == ElementKind.METHOD) {
                methodName = node.getName();
                if (node instanceof Path.MethodNode) {
                    paramTypes = ((Path.MethodNode) node).getParameterTypes().toArray(new Class[0]);
                }
            } else if (node.getKind() == ElementKind.PARAMETER && node instanceof Path.ParameterNode) {
                paramIndex = ((Path.ParameterNode) node).getParameterIndex();
            }
        }
        if (methodName == null || paramIndex < 0) {
            return null;
        }

        String sig = methodName + paramTypesKey(paramTypes);
        String cacheKey = v.getRootBeanClass().getName() + "#" + sig + ":" + paramIndex + ":" + constraintName;
        final String mn = methodName;
        final int pi = paramIndex;
        final Class<?>[] pt = paramTypes;
        String result = CACHE.computeIfAbsent(cacheKey, k ->
                resolveParamI18nKey(v.getRootBeanClass(), mn, pt, pi, constraintName));
        return result.isEmpty() ? null : result;
    }

    public static String getFieldKey(Class<?> targetClass, String fieldName, String constraintName) {
        String cacheKey = targetClass.getName() + ":" + fieldName + ":" + constraintName;
        String result = CACHE.computeIfAbsent(cacheKey, k -> {
            Field field = ReflectionUtils.findField(targetClass, fieldName);
            if (field == null) {
                return EMPTY;
            }
            return matchFromI18n(field.getAnnotation(I18n.class), constraintName);
        });
        return result.isEmpty() ? null : result;
    }

    // ==================== 内部方法 ====================

    private static String paramTypesKey(Class<?>[] paramTypes) {
        if (paramTypes == null || paramTypes.length == 0) {
            return "()";
        }
        String[] names = new String[paramTypes.length];
        for (int i = 0; i < paramTypes.length; i++) {
            names[i] = paramTypes[i].getSimpleName();
        }
        return Arrays.toString(names);
    }

    private static String resolveParamI18nKey(Class<?> beanClass, String methodName, Class<?>[] paramTypes, int paramIndex, String constraintName) {
        for (Method method : beanClass.getDeclaredMethods()) {
            if (method.getName().equals(methodName) && Arrays.equals(method.getParameterTypes(), paramTypes)) {
                if (paramIndex < method.getParameters().length) {
                    return matchFromI18n(method.getParameters()[paramIndex].getAnnotation(I18n.class), constraintName);
                }
            }
        }
        return EMPTY;
    }

    private static String matchFromI18n(I18n i18n, String constraintName) {
        if (i18n == null) {
            return EMPTY;
        }
        for (I18nKey ik : i18n.value()) {
            if (ik.targetClass().getSimpleName().equals(constraintName)) {
                return ik.key();
            }
        }
        return EMPTY;
    }
}
