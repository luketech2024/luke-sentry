package com.luke.sentry.sdk.utils.gc;

/**
 * GC 指标采集器接口。
 */
public interface GcMetricAccessor {
    /**
     * 采集一次 GC 指标。
     *
     * @return 单次采集的增量指标
     */
    GcMetric collect();
}

