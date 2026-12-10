package com.luke.sentry.server.entity;

import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTab;
import com.luke.sentry.storage.annotation.PointTag;
import com.luke.sentry.storage.annotation.PointTime;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.util.Date;
import java.util.concurrent.TimeUnit;

@Data
@EqualsAndHashCode
public class JvmEntity implements Serializable  {


    /**
     * measurement 对应mysql 表名
     */
    @PointTab(prefix = "[jvm]")
    private String measurement;

    /**
     * 应用名称
     */
    @PointField
    private String appName;

    /**
     * 实例名称
     */
    @PointTag
    private String instanceName;

    /**
     * 应用IP  pod ip
     */
    @PointField
    private String hostIP;

    /**
     * 采集时间
     */
    @PointTime(unit = TimeUnit.MILLISECONDS)
    private Date collectTime;

    /**
     * 使用的堆内存
     */
    @PointField
    long usedHeapMemory;

    /**
     * 最大的堆内存
     */
    @PointField
    long maxHeapMemory;

    /**
     * 使用的非堆内存
     */
    @PointField
    long usedNonHeapMemory;

    /**
     * 最大的非堆内存
     */
    @PointField
    long maxNonHeapMemory;

    /**
     * 文件源
     */
    @PointField
    String source;

    /**
     * 项目
     */
    @PointField
    String projectKey;

    /**
     * 采集类型  启动：START、RUN、END
     */
    @PointField
    private String type;

    /**
     * cpu使用百分比
     */
    @PointField
    double cpuUsage;

    /**
     * GC 名称（取自 GarbageCollectorMXBean#getName，便于识别当前 GC 策略）
     */
    @PointField
    private String gcName;

    /**
     * young GC（新生代）在本次采集周期内发生的次数（增量）
     */
    @PointField
    private long ygcCount;

    /**
     * young GC（新生代）在本次采集周期内的总耗时（增量，单位：ms）
     */
    @PointField
    private long ygcTime;

    /**
     * old/full GC（老年代/Full GC）在本次采集周期内发生的次数（增量）
     */
    @PointField
    private long ogcCount;

    /**
     * old/full GC（老年代/Full GC）在本次采集周期内的总耗时（增量，单位：ms）
     */
    @PointField
    private long ogcTime;

    /**
     * 非分代/特殊 GC（如 ZGC）在本次采集周期内发生的次数（增量）
     */
    @PointField
    private long ngcCount;

    /**
     * 非分代/特殊 GC（如 ZGC）在本次采集周期内的总耗时（增量，单位：ms）
     */
    @PointField
    private long ngcTime;

}
