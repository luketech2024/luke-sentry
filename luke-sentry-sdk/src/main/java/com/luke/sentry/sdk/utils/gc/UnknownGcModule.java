package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

/**
 * 未识别到 GC 策略时的兜底实现：尝试把所有 bean 的 count/time 聚合到 ngc 上，避免完全没有数据。
 */
public class UnknownGcModule implements GcMetricAccessor {
    private final List<GarbageCollectorMXBean> beans;

    private volatile long lastCount = 0;
    private volatile long lastTime = 0;

    public UnknownGcModule(List<GarbageCollectorMXBean> beans) {
        this.beans = beans;
    }

    @Override
    public GcMetric collect() {
        long totalCount = 0;
        long totalTime = 0;
        String gcName = null;

        for (GarbageCollectorMXBean bean : beans) {
            final String name = bean.getName();
            if (gcName == null) {
                gcName = name;
            }
            totalCount += GcModule.safe(bean.getCollectionCount());
            totalTime += GcModule.safe(bean.getCollectionTime());
        }

        final long countDelta = GcModule.delta(totalCount, lastCount);
        final long timeDelta = GcModule.delta(totalTime, lastTime);
        lastCount = totalCount;
        lastTime = totalTime;

        return new GcMetric(gcName, 0, 0, 0, 0, countDelta, timeDelta);
    }
}

