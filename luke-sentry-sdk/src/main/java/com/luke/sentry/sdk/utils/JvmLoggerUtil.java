package com.luke.sentry.sdk.utils;

import com.luke.sentry.sdk.report.SentryReporter;


import com.luke.sentry.sdk.entity.JvmEntity;
import com.luke.sentry.sdk.enums.JvmTypeEnum;
import com.luke.sentry.sdk.utils.gc.GcMetric;
import com.luke.sentry.sdk.utils.gc.GcProvider;

import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.MemoryUsage;
import java.util.Date;

public class JvmLoggerUtil {

    //应用启动标识
    static  boolean startFlag = false;

    //应用关闭标识
    static  boolean endFlag = false;

    static public void runLogInfo(double cpuUsagePercent){

        //应用启动日志
        if (!startFlag){
            JvmEntity jvmEntity = new JvmEntity();
            jvmEntity.setCollectTime(new Date());
            jvmEntity.setType(JvmTypeEnum.START.getCode());
            SentryReporter.reportJvm(jvmEntity);
            startFlag = true;
        }

        MemoryMXBean memoryMXBean = ManagementFactory.getMemoryMXBean();
        MemoryUsage heapMemoryUsage = memoryMXBean.getHeapMemoryUsage();
        MemoryUsage nonHeapMemoryUsage = memoryMXBean.getNonHeapMemoryUsage();
        JvmEntity jvmEntity = new JvmEntity();
        jvmEntity.setCollectTime(new Date());
        jvmEntity.setUsedHeapMemory(heapMemoryUsage.getUsed());
        jvmEntity.setMaxHeapMemory(heapMemoryUsage.getMax());
        jvmEntity.setUsedNonHeapMemory(nonHeapMemoryUsage.getUsed());
        jvmEntity.setMaxNonHeapMemory(nonHeapMemoryUsage.getMax());
        //cpu使用百分比
        jvmEntity.setCpuUsage(cpuUsagePercent);

        // GC 采集：使用 MXBean 的累计 count/time 做周期增量差分（参考 SkyWalking 思路，但不复用其类）
        try {
            GcMetric gcMetric = GcProvider.INSTANCE.collect();
            if (gcMetric != null) {
                jvmEntity.setGcName(gcMetric.getGcName());
                jvmEntity.setYgcCount(gcMetric.getYgcCount());
                jvmEntity.setYgcTime(gcMetric.getYgcTime());
                jvmEntity.setOgcCount(gcMetric.getOgcCount());
                jvmEntity.setOgcTime(gcMetric.getOgcTime());
                jvmEntity.setNgcCount(gcMetric.getNgcCount());
                jvmEntity.setNgcTime(gcMetric.getNgcTime());
            }
        } catch (Throwable t) {
            // 采集失败不影响业务线程
        }

        jvmEntity.setType(JvmTypeEnum.RUN.getCode());
        SentryReporter.reportJvm(jvmEntity);
    }

    static public void endLogInfo(){

        //应用关闭
        if (!endFlag){
            JvmEntity jvmEntity = new JvmEntity();
            jvmEntity.setCollectTime(new Date());
            jvmEntity.setType(JvmTypeEnum.END.getCode());
            SentryReporter.reportJvm(jvmEntity);
            endFlag = true;
        }
    }

}
