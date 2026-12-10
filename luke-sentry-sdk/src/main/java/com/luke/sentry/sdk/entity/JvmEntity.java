package com.luke.sentry.sdk.entity;

import com.luke.sentry.sdk.utils.AppUtil;

import java.util.Date;

public class JvmEntity {

    /**
     * 应用名称
     */
    private static final String appName = AppUtil.getAppName();

    /**
     * 实例名称
     */
    private static final String instanceName = AppUtil.getInstanceName();

    /**
     * 应用IP
     */
    private static final  String hostIP = AppUtil.getHostIP();

    /**
     * 采集类型  启动：START、RUN、END
     */
    private String type;

    /**
     * 采集时间
     */
    private Date collectTime;

    /**
     * 使用的堆内存
     */
    long usedHeapMemory;

    /**
     * 最大的堆内存
     */
    long maxHeapMemory;

    /**
     * 使用的非堆内存
     */
    long usedNonHeapMemory;

    /**
     * 最大的非堆内存
     */
    long maxNonHeapMemory;

    /**
     * cpu使用百分比
     */
    double cpuUsage;

    /**
     * GC 名称（取自 GarbageCollectorMXBean#getName，便于识别当前 GC 策略）
     */
    private String gcName;

    /**
     * young GC（新生代）在本次采集周期内发生的次数（增量）
     */
    private long ygcCount;

    /**
     * young GC（新生代）在本次采集周期内的总耗时（增量，单位：ms）
     */
    private long ygcTime;

    /**
     * old/full GC（老年代/Full GC）在本次采集周期内发生的次数（增量）
     */
    private long ogcCount;

    /**
     * old/full GC（老年代/Full GC）在本次采集周期内的总耗时（增量，单位：ms）
     */
    private long ogcTime;

    /**
     * 非分代/特殊 GC（如 ZGC）在本次采集周期内发生的次数（增量）
     */
    private long ngcCount;

    /**
     * 非分代/特殊 GC（如 ZGC）在本次采集周期内的总耗时（增量，单位：ms）
     */
    private long ngcTime;

    public String getAppName() {
        return appName;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public String getHostIP() {
        return hostIP;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Date getCollectTime() {
        return collectTime;
    }

    public void setCollectTime(Date collectTime) {
        this.collectTime = collectTime;
    }

    public long getUsedHeapMemory() {
        return usedHeapMemory;
    }

    public void setUsedHeapMemory(long usedHeapMemory) {
        this.usedHeapMemory = usedHeapMemory;
    }

    public long getMaxHeapMemory() {
        return maxHeapMemory;
    }

    public void setMaxHeapMemory(long maxHeapMemory) {
        this.maxHeapMemory = maxHeapMemory;
    }

    public long getUsedNonHeapMemory() {
        return usedNonHeapMemory;
    }

    public void setUsedNonHeapMemory(long usedNonHeapMemory) {
        this.usedNonHeapMemory = usedNonHeapMemory;
    }

    public long getMaxNonHeapMemory() {
        return maxNonHeapMemory;
    }

    public void setMaxNonHeapMemory(long maxNonHeapMemory) {
        this.maxNonHeapMemory = maxNonHeapMemory;
    }

    public double getCpuUsage() {
        return cpuUsage;
    }

    public void setCpuUsage(double cpuUsage) {
        this.cpuUsage = cpuUsage;
    }

    public String getGcName() {
        return gcName;
    }

    public void setGcName(String gcName) {
        this.gcName = gcName;
    }

    public long getYgcCount() {
        return ygcCount;
    }

    public void setYgcCount(long ygcCount) {
        this.ygcCount = ygcCount;
    }

    public long getYgcTime() {
        return ygcTime;
    }

    public void setYgcTime(long ygcTime) {
        this.ygcTime = ygcTime;
    }

    public long getOgcCount() {
        return ogcCount;
    }

    public void setOgcCount(long ogcCount) {
        this.ogcCount = ogcCount;
    }

    public long getOgcTime() {
        return ogcTime;
    }

    public void setOgcTime(long ogcTime) {
        this.ogcTime = ogcTime;
    }

    public long getNgcCount() {
        return ngcCount;
    }

    public void setNgcCount(long ngcCount) {
        this.ngcCount = ngcCount;
    }

    public long getNgcTime() {
        return ngcTime;
    }

    public void setNgcTime(long ngcTime) {
        this.ngcTime = ngcTime;
    }
}
