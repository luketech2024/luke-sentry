package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

/**
 * 分代 GC 的通用采集逻辑（参考 SkyWalking：按 bean 名称匹配 young/old，然后采集“累计值的增量差”）。
 */
public abstract class GcModule implements GcMetricAccessor {
    private final List<GarbageCollectorMXBean> beans;

    private volatile long lastOldCount = 0;
    private volatile long lastYoungCount = 0;
    private volatile long lastOldTime = 0;
    private volatile long lastYoungTime = 0;

    protected GcModule(List<GarbageCollectorMXBean> beans) {
        this.beans = beans;
    }

    @Override
    public GcMetric collect() {
        long yCountDelta = 0;
        long yTimeDelta = 0;
        long oCountDelta = 0;
        long oTimeDelta = 0;

        String gcName = null;
        for (GarbageCollectorMXBean bean : beans) {
            final String name = bean.getName();
            if (gcName == null) {
                gcName = name;
            }

            if (name.equals(getYoungGcName())) {
                final long count = safe(bean.getCollectionCount());
                final long time = safe(bean.getCollectionTime());

                yCountDelta = delta(count, lastYoungCount);
                yTimeDelta = delta(time, lastYoungTime);

                lastYoungCount = count;
                lastYoungTime = time;
            } else if (name.equals(getOldGcName())) {
                final long count = safe(bean.getCollectionCount());
                final long time = safe(bean.getCollectionTime());

                oCountDelta = delta(count, lastOldCount);
                oTimeDelta = delta(time, lastOldTime);

                lastOldCount = count;
                lastOldTime = time;
            }
        }

        return new GcMetric(gcName, yCountDelta, yTimeDelta, oCountDelta, oTimeDelta, 0, 0);
    }

    protected abstract String getOldGcName();

    protected abstract String getYoungGcName();

    protected static long safe(long v) {
        // MXBean 在某些实现下会返回 -1 表示不可用
        return v < 0 ? 0 : v;
    }

    protected static long delta(long current, long last) {
        final long d = current - last;
        // 进程重启/回绕等情况下，避免出现负数
        return d < 0 ? 0 : d;
    }
}

