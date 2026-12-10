package com.luke.sentry.agent.apm.utils;

import com.sun.management.OperatingSystemMXBean;

import java.lang.management.ManagementFactory;

public class CpuUtil {

    private final OperatingSystemMXBean osMBean = (OperatingSystemMXBean) ManagementFactory.getOperatingSystemMXBean();

    private long lastCPUTimeNs;
    private long lastSampleTimeNs;
    public final int cpuCoreNum;

    public CpuUtil() {
        cpuCoreNum = ManagementFactory.getOperatingSystemMXBean().getAvailableProcessors();;
        this.lastCPUTimeNs = this.getCpuTime();
        this.lastSampleTimeNs = System.nanoTime();

    }

    private long getCpuTime() {
        return this.osMBean.getProcessCpuTime();
    }

    public double getUsagePercent() {
        long cpuTime = this.getCpuTime();
        long cpuCost = cpuTime - this.lastCPUTimeNs;
        long now = System.nanoTime();

        double usagePercent = 0;
        try {
            usagePercent = (double)cpuCost * 1.0 / (double)((now - this.lastSampleTimeNs) * (long)this.cpuCoreNum) * 100.0;
        } finally {
            this.lastCPUTimeNs = cpuTime;
            this.lastSampleTimeNs = now;
        }
        return usagePercent;
    }
}
