package com.luke.sentry.sdk;

import com.luke.sentry.sdk.utils.AppUtil;
import java.util.Date;

/**
 * 应用元数据
 */
public class AppMeta {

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
    private static final String hostIP = AppUtil.getHostIP();

    public AppMeta() {}

    public AppMeta(Date time) {
        this.happenTime = time;
    }

    /**
     * 发生时间
     */
    private Date happenTime;

    public String getAppName() {
        return appName;
    }

    public String getInstanceName() {
        return instanceName;
    }

    public String getHostIP() {
        return hostIP;
    }

    public Date getHappenTime() {
        return happenTime;
    }
}


