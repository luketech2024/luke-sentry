package com.luke.sentry.server.entity;

import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ThresholdTypeEnum {

    SUCC_RATE("成功率"),
    JVM_RATE("堆内存使用率"),
    CPU_RATE("CPU使用率"),
    GC_RATE("gc监控"),
    STATUS_RATE("应用状态通知")
    ;

    private String desc;
}
