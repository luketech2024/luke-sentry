package com.luke.sentry.sdk.utils.gc;

import java.lang.management.GarbageCollectorMXBean;
import java.lang.management.ManagementFactory;
import java.util.List;

/**
 * GC 采集入口：根据 GC MXBean 的名称选择合适的采集模块。
 *
 * <p>实现思路参考 SkyWalking，但不复用其任何类。</p>
 */
public enum GcProvider {
    INSTANCE;

    private final List<GarbageCollectorMXBean> beans;
    private final GcMetricAccessor accessor;

    GcProvider() {
        this.beans = ManagementFactory.getGarbageCollectorMXBeans();

        GcMetricAccessor found = null;
        String chosenName = null;
        for (GarbageCollectorMXBean bean : beans) {
            final String name = bean.getName();
            final GcMetricAccessor a = findByBeanName(name, beans);
            if (a != null) {
                found = a;
                chosenName = name;
                break;
            }
        }

        if (found == null) {
            this.accessor = new UnknownGcModule(beans);
        } else {
            this.accessor = found;
        }
    }

    public GcMetric collect() {
        return accessor.collect();
    }

    private static GcMetricAccessor findByBeanName(String name, List<GarbageCollectorMXBean> beans) {
        if (name == null) {
            return null;
        }
        if (name.contains("PS")) {
            // Parallel (Old) collector (-XX:+UseParallelOldGC)
            return new ParallelGcModule(beans);
        } else if (name.contains("ConcurrentMarkSweep")) {
            // CMS collector (-XX:+UseConcMarkSweepGC)
            return new CmsGcModule(beans);
        } else if (name.contains("G1")) {
            // G1 collector (-XX:+UseG1GC)
            return new G1GcModule(beans);
        } else if (name.equals("MarkSweepCompact")) {
            // Serial collector (-XX:+UseSerialGC)
            return new SerialGcModule(beans);
        } else if (name.contains("ZGC")) {
            // Z garbage collector (-XX:+UseZGC)
            return new ZGcModule(beans);
        }
        return null;
    }
}

