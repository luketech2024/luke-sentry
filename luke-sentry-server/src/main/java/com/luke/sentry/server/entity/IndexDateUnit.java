package com.luke.sentry.server.entity;

import cn.hutool.core.date.DateField;
import java.util.Arrays;

/**
 * 时间单位
 */
public enum IndexDateUnit {

    /**
     * 分钟
     */
    MINUTE("m", "分钟", DateField.MINUTE),

    /**
     * 小时
     */
    HOUR("h", "小时", DateField.HOUR),

    /**
     * 天
     */
    DAY("d", "天", DateField.DAY_OF_YEAR),
    ;

    private String unit;

    private String msg;

    private DateField field;

    IndexDateUnit(String unit, String msg, DateField field) {
        this.msg = msg;
        this.unit = unit;
        this.field = field;
    }

    public String getUnit() {
        return unit;
    }

    public String getMsg() {
        return msg;
    }

    public DateField getField() {
        return field;
    }

    public static IndexDateUnit getByShortName(String shortName) {
        return Arrays.stream(values()).filter(f -> f.getUnit().equals(shortName)).findFirst().orElse(null);
    }

    public static String getMsg(String name) {
        return Arrays.stream(values()).filter(f -> f.name().equalsIgnoreCase(name)).findFirst().map(m -> m.getMsg()).orElse("");
    }

    public static String getUnit(String name) {
        return Arrays.stream(values()).filter(f -> f.name().equalsIgnoreCase(name)).findFirst().map(m -> m.getUnit()).orElse("m");
    }
}
