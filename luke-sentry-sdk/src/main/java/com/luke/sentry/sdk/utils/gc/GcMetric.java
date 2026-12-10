package com.luke.sentry.sdk.utils.gc;

/**
 * GC 指标（单次采集结果）。
 *
 * <p>count/time 都是“增量”，即与上一次采集结果相比的差值。</p>
 */
public class GcMetric {
    /**
     * 当前 JVM 的 GC 名称（来自 GarbageCollectorMXBean#getName），用于辅助判断 GC 策略与排查。
     */
    private final String gcName;

    /**
     * young GC 次数（增量）
     */
    private final long ygcCount;

    /**
     * young GC 总耗时（增量，ms）
     */
    private final long ygcTime;

    /**
     * old/full GC 次数（增量）
     */
    private final long ogcCount;

    /**
     * old/full GC 总耗时（增量，ms）
     */
    private final long ogcTime;

    /**
     * non-generational / 特殊 GC（如 ZGC）次数（增量）
     */
    private final long ngcCount;

    /**
     * non-generational / 特殊 GC（如 ZGC）总耗时（增量，ms）
     */
    private final long ngcTime;

    public GcMetric(String gcName, long ygcCount, long ygcTime, long ogcCount, long ogcTime, long ngcCount, long ngcTime) {
        this.gcName = gcName;
        this.ygcCount = ygcCount;
        this.ygcTime = ygcTime;
        this.ogcCount = ogcCount;
        this.ogcTime = ogcTime;
        this.ngcCount = ngcCount;
        this.ngcTime = ngcTime;
    }

    public String getGcName() {
        return gcName;
    }

    public long getYgcCount() {
        return ygcCount;
    }

    public long getYgcTime() {
        return ygcTime;
    }

    public long getOgcCount() {
        return ogcCount;
    }

    public long getOgcTime() {
        return ogcTime;
    }

    public long getNgcCount() {
        return ngcCount;
    }

    public long getNgcTime() {
        return ngcTime;
    }
}

