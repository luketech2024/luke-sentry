package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class FrontMonitorToday implements Serializable {

    /**
     * 应用名称
     */
    private String appName;

    /**
     * app说明
     */
    private String appNote;

    /**
     * 应用标签
     */
    private String tags;

    /**
     * 统计今天 PV
     */
    private long curPv;

    /**
     * 统计今天 UV
     */
    private long totalUv;

    /**
     * 统计今天 老用户的UV newStatus
     */
    private long oldUv;

    /**
     * 今天新用户
     */
    private long newUv;

    /**
     * 健康分（成功率）
     */
    private int healthScore;

    private double jsErrorRate;

    private double customErrorRate;

    private double apiErrorRate;

    private double resourceErrorRate;
}
