package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.util.List;

/**
 * ZGC 的采集逻辑（参考 SkyWalking）：不同 JDK 会暴露不同的 bean 名称组合。
 *
 * <p>这里统一聚合到 NORMAL 指标：ngcCount/ngcTime。</p>
 */
public class ZGcModule implements GcMetricAccessor {
    private final List<GarbageCollectorMXBean> beans;

    private volatile long lastCount = 0;
    private volatile long lastTime = 0;

    public ZGcModule(List<GarbageCollectorMXBean> beans) {
        this.beans = beans;
    }

    @Override
    public GcMetric collect() {
        long countDelta = 0;
        long timeDelta = 0;
        String gcName = null;

        for (GarbageCollectorMXBean bean : beans) {
            final String name = bean.getName();
            if (gcName == null) {
                gcName = name;
            }

            if (name.equals("ZGC")) {
                final long count = GcModule.safe(bean.getCollectionCount());
                final long time = GcModule.safe(bean.getCollectionTime());
                countDelta = GcModule.delta(count, lastCount);
                timeDelta = GcModule.delta(time, lastTime);
                lastCount = count;
                lastTime = time;
            } else if (name.equals("ZGC Cycles")) {
                final long count = GcModule.safe(bean.getCollectionCount());
                countDelta = GcModule.delta(count, lastCount);
                lastCount = count;
            } else if (name.equals("ZGC Pauses")) {
                final long time = GcModule.safe(bean.getCollectionTime());
                timeDelta = GcModule.delta(time, lastTime);
                lastTime = time;
            }
        }

        return new GcMetric(gcName, 0, 0, 0, 0, countDelta, timeDelta);
    }
}

