package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * 接口监控今日数据
 */
@Data
public class ApiMonitorToday implements Serializable {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * api名称
     */
    private String apiName;

    /**
     * api说明
     */
    private String apiNote;

    /**
     * 请求总量
     */
    private long requestCount;

    /**
     * 成功数量
     */
    private long successCount;

    /**
     * 异常数量
     */
    private long exceptionCount;

    /**
     * 告警数量
     */
    private long alerterCount;

    /**
     * 健康分（成功率）
     */
    private int healthScore;

    /**
     * 异常率
     */
    private String exceptionRate;

    /**
     * 平均耗时
     */
    private String avgElpasedTime;

    /**
     * 自定义异常数量
     */
    private long customExpCount;

    /**
     * 运行时异常数量
     */
    private long runtimeExpCount;

}
