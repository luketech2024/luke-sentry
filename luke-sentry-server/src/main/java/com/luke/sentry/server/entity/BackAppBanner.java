package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class BackAppBanner implements Serializable {

    private String appName;

    private String appNote;

    /**
     * 接口总数
     */
    private int apiTotal;

    /**
     * 活跃的实例数
     */
    private int activeInstance;

    /**
     * 异常规则数量
     */
    private int expRuleTotal;

    /**
     * 告警规则数量
     */
    private int alterRuleTotal;
}
