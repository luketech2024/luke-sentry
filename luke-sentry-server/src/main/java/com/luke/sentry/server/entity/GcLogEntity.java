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
public class GcLogEntity implements Serializable {

    /**
     * measurement 对应mysql 表名
     */
    @PointTab(prefix = "[gc]")
    private String measurement;

    /**
     * 项目
     */
    @PointField
    String projectKey;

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
    @PointField
    private Date collectTime;

    /**
     * GC类型（FullGC、GC、OutOfMemory）
     */
    @PointField
    private String type;

    /**
     * GC的原因，如"Allocation Failure"或"Ergonomics"
     */
    @PointField
    private String cause;

    /**
     * 年轻代GC前大小（PSYoungGen）
     */
    @PointField
    private Long youngGenBefore;

    /**
     * 年轻代GC后大小（PSYoungGen）
     */
    @PointField
    private Long youngGenAfter;

    /**
     * 年轻代大小（PSYoungGen）
     */
    @PointField
    private Long youngGenTotal;

    /**
     * 老年代GC前大小（ParOldGen）
     */
    @PointField
    private Long oldGenBefore;

    /**
     * 老年代GC后大小（ParOldGen）
     */
    @PointField
    private Long oldGenAfter;

    /**
     * 老年代大小（ParOldGen）
     */
    @PointField
    private Long oldGenTotal;

    /**
     * 堆内存GC前大小
     */
    @PointField
    private Long heapBefore;

    /**
     * 堆内存GC后大小
     */
    @PointField
    private Long heapAfter;

    /**
     * 堆内存总大小
     */
    @PointField
    private Long heapTotal;

    /**
     * 元空间GC前大小（Metaspace）
     */
    @PointField
    private Long metaBefore;

    /**
     * 元空间GC后大小（Metaspace）
     */
    @PointField
    private Long metaAfter;

    /**
     * 元空间大小（Metaspace）
     */
    @PointField
    private Long metaTotal;

    /**
     * GC持续时间
     */
    @PointField
    private Double duration;

    /**
     * 用户空间时间（Times）
     */
    @PointField
    private Double userTime;

    /**
     * 系统空间时间（Times）
     */
    @PointField
    private Double sysTime;

    /**
     * 真实时间（Times）
     */
    @PointField
    private Double realTime;

    /**
     * gc发生时间
     */
    @PointTime(unit = TimeUnit.MILLISECONDS)
    private Long gcTime;

    /**
     * gc源字符串
     */
    @PointField
    private String origin;


}
