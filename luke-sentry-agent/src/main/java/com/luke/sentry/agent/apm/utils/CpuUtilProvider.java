package com.luke.sentry.agent.apm.utils;

public enum CpuUtilProvider {

    INSTANCE;

    private CpuUtil cpuUtil;

    private CpuUtilProvider() {
        this.cpuUtil = new CpuUtil();
    }

    public double getCpuUsagePercent(){
        return this.cpuUtil.getUsagePercent();
    }

    public int getCpuCoreNum(){
        return this.cpuUtil.cpuCoreNum;
    }

}