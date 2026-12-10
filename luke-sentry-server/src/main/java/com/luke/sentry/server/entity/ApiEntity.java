package com.luke.sentry.server.entity;

import com.alibaba.fastjson.JSON;
import com.luke.sentry.storage.annotation.PointField;
import com.luke.sentry.storage.annotation.PointTab;
import com.luke.sentry.storage.annotation.PointTag;
import com.luke.sentry.storage.annotation.PointTime;
import java.io.Serializable;
import java.util.Date;
import java.util.concurrent.TimeUnit;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 接口实体
 */
@Data
@EqualsAndHashCode
public class ApiEntity implements Serializable {

    /**
     * 所属项目
     */
    private String projectKey;

    /**
     * 应用名称
     */
    private String appName;

    /**
     * 实例名称
     */
    @PointTag
    private String instanceName;

    /**
     * 目标接口
     */
    @PointTab(prefix = "[api]")
    private String targetApi;

    /**
     * 接口说明
     */
    @PointField
    private String apiNote;

    /**
     * 请求参数（json格式）
     */
    @PointField
    private JSON args;

    /**
     * 响应参数（json格式）
     */
    @PointField
    private JSON returnVal;

    /**
     * 方法入栈时间
     */
    @PointTime(unit = TimeUnit.NANOSECONDS)
    private Long entryTime;

    /**
     * 方法出栈时间
     */
    @PointField
    private Date outTime;

    /**
     * Influx 入库时间，由 server 在写入前设置，与 outTime 等时间格式一致；用于端到端可见延迟统计 ingestTime - outTime
     */
    @PointField
    private Date ingestTime;

    /**
     * Kafka 消费时间，用于端到端延时追踪，不存储到 InfluxDB
     */
    private Date kafkaConsumeTime;

    /**
     * 提交线程池时间，不存储到 InfluxDB
     */
    private Date submitToPoolTime;

    /**
     * 线程池开始处理时间，不存储到 InfluxDB
     */
    private Date poolStartProcessTime;

    /**
     * InfluxDB 处理完成时间，不存储到 InfluxDB
     */
    private Date influxdbDoneTime;

    /**
     * 方法耗时
     */
    @PointField
    private long elpasedTime;

    /**
     * skyWalking 追踪ID
     */
    @PointField
    private String traceID;

    /**
     * 调用情况：成功、失败
     */
    @PointTag
    private boolean successed;

    /**
     * 失败原因
     */
    @PointField
    private String failureReason;

    @PointTag
    private long ruleId;

    @PointField
    private String errorMsg;
}
