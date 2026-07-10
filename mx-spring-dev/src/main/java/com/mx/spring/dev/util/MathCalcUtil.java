package com.mx.spring.dev.util;

import cn.hutool.core.convert.Convert;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @Author: mengxiang.
 * @Date 2026/7/7.
 * @Time: 16:13.
 * @Description:
 */
public class MathCalcUtil {

    /**
     * 默认除法运算精度
     */
    private static final int DEFAULT_DIV_SCALE = 10;

    private BigDecimal value;

    private int scale = -1;

    private RoundingMode roundingMode = RoundingMode.HALF_EVEN;

    private MathCalcUtil(double value) {
        this.value = new BigDecimal(Double.toString(value));
    }

    private MathCalcUtil(String value) {
        this.value = new BigDecimal(value);
    }

    private MathCalcUtil(BigDecimal value) {
        this.value = value;
    }

    public static MathCalcUtil bind(double value) {
        return new MathCalcUtil(value);
    }

    public static MathCalcUtil bind(String value) {
        return new MathCalcUtil(value);
    }

    public static MathCalcUtil bind(BigDecimal value) {
        return new MathCalcUtil(value);
    }

    //

    public MathCalcUtil scale(int scale) {
        if (scale < 0) {
            throw new IllegalArgumentException("the scale must be a positive integer or zero.");
        }
        this.scale = scale;
        return this;
    }

    public MathCalcUtil roundUp() {
        roundingMode = RoundingMode.UP;
        return this;
    }

    public MathCalcUtil roundDown() {
        roundingMode = RoundingMode.DOWN;
        return this;
    }

    public MathCalcUtil roundCeiling() {
        roundingMode = RoundingMode.CEILING;
        return this;
    }

    public MathCalcUtil roundFloor() {
        roundingMode = RoundingMode.FLOOR;
        return this;
    }

    public MathCalcUtil roundHalfUp() {
        roundingMode = RoundingMode.HALF_UP;
        return this;
    }

    public MathCalcUtil roundHalfDown() {
        roundingMode = RoundingMode.HALF_DOWN;
        return this;
    }

    public MathCalcUtil roundHalfEven() {
        roundingMode = RoundingMode.HALF_EVEN;
        return this;
    }

    public MathCalcUtil roundUnnecessary() {
        roundingMode = RoundingMode.UNNECESSARY;
        return this;
    }

    //

    public MathCalcUtil add(double value) {
        this.value = this.value.add(new BigDecimal(Double.toString(value)));
        return this;
    }

    public MathCalcUtil add(String value) {
        this.value = this.value.add(new BigDecimal(value));
        return this;
    }

    public MathCalcUtil add(BigDecimal value) {
        this.value = this.value.add(value);
        return this;
    }

    //

    public MathCalcUtil sub(double value) {
        this.value = this.value.subtract(new BigDecimal(Double.toString(value)));
        return this;
    }

    public MathCalcUtil sub(String value) {
        this.value = this.value.subtract(new BigDecimal(value));
        return this;
    }

    public MathCalcUtil sub(BigDecimal value) {
        this.value = this.value.subtract(value);
        return this;
    }

    //

    public MathCalcUtil mul(double value) {
        this.value = this.value.multiply(new BigDecimal(Double.toString(value)));
        return this;
    }

    public MathCalcUtil mul(String value) {
        this.value = this.value.multiply(new BigDecimal(value));
        return this;
    }

    public MathCalcUtil mul(BigDecimal value) {
        this.value = this.value.multiply(value);
        return this;
    }

    //

    public MathCalcUtil div(double value) {
        return div(new BigDecimal(Double.toString(value)));
    }

    public MathCalcUtil div(String value) {
        return div(new BigDecimal(value));
    }

    public MathCalcUtil div(BigDecimal value) {
        this.value = this.value.divide(value, (scale >= 0 ? scale : DEFAULT_DIV_SCALE), roundingMode);
        return this;
    }

    //

    public MathCalcUtil round() {
        value = value.setScale((scale >= 0 ? scale : DEFAULT_DIV_SCALE), roundingMode);
        return this;
    }

    //

    /**
     * 获取当前值对象
     *
     * @return 返回当前值对象
     * @since 2.1.0
     */
    public BigDecimal value() {
        return value;
    }

    // ==================== 类型转换 ====================

    public BigDecimal toBigDecimal() {
        int s = scale >= 0 ? scale : DEFAULT_DIV_SCALE;
        return value.setScale(s, roundingMode);
    }

    public String toStr() {
        return Convert.toStr(toBigDecimal());
    }

    public int toInt() {
        return Convert.toInt(toBigDecimal());
    }

    public long toLong() {
        return Convert.toLong(toBigDecimal());
    }

    public double toDouble() {
        return Convert.toDouble(toBigDecimal());
    }

    public float toFloat() {
        return Convert.toFloat(toBigDecimal());
    }

    public <T> T to(Class<T> clazz) {
        return Convert.convert(clazz, toBigDecimal());
    }
}
