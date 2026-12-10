package com.luke.sentry.agent.apm.jvm;

import com.luke.sentry.agent.apm.utils.CpuUtilProvider;
import org.apache.skywalking.apm.agent.core.boot.BootService;
import org.apache.skywalking.apm.agent.core.boot.DefaultImplementor;
import org.apache.skywalking.apm.agent.core.logging.api.ILog;
import org.apache.skywalking.apm.agent.core.logging.api.LogManager;
import org.apache.skywalking.apm.agent.core.plugin.loader.InterceptorInstanceLoader;
import org.apache.skywalking.apm.util.StringUtil;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

@DefaultImplementor
public class JVMServiceExtension implements BootService {


    private static final ILog logger = LogManager.getLogger(JVMServiceExtension.class);

    private ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor();

    private Class<?> jvmLoggerUtilClass = null;

    private Method runLogInfoMethod = null;

    private Method endLogInfoMethod = null;

    private boolean collect = false;

    private Long frequency = 15L;


    @Override
    public void prepare() throws Exception {
        // 可以在此处初始化、准备所需的资源或者执行其他操作
//        logger.error("初始化");
        String collectStatus = System.getProperty("jvm.collect.enabled");
        String frequencyNum = System.getProperty("jvm.collect.frequency");
        if (!StringUtil.isEmpty(collectStatus)){
            collect = Boolean.valueOf(collectStatus);
        }

        //采集频率不小于10s
        if (!StringUtil.isEmpty(frequencyNum)){
            Long num = Long.valueOf(frequencyNum);
            if (num >= 10){
                frequency = num;
            }
        }
    }

    @Override
    public void boot() throws Exception {

//        logger.error("应用启动了");

    }

    @Override
    public void onComplete() throws Throwable {
//        logger.error("启动完成");

        if (!collect){
//            logger.info("不采集");
            return;
        }

        //应用运行
        scheduledExecutorService.scheduleAtFixedRate(new Runnable() {

            @Override
            public void run() {

                if (runLogInfoMethod != null){
                    // 由于runLogInfo是静态方法，不需要实例对象，因此传入null作为调用者对象
                    try {
//                        double cpuUsagePercent = CPUProvider.INSTANCE.getCpuMetric().getUsagePercent();
//                        int cpuCoreNum = CpuUtilProvider.INSTANCE.getCpuCoreNum();
                        double cpuUsagePercent = CpuUtilProvider.INSTANCE.getCpuUsagePercent();
                        if (cpuUsagePercent > 100.00d){
                            cpuUsagePercent = 100.00d;
                        }
//                        logger.error("cpu 核心数 cpuCoreNum:"+cpuCoreNum);
//                        logger.error("cpu 使用百分比 cpuUsagePercent:"+cpuUsagePercent);
                        runLogInfoMethod.invoke(null,cpuUsagePercent);
                    } catch (Exception e) {
                        logger.error("日志收集方法执行错误",e);
                    }
                } else {
                    getJvmLoggerUtilClass();
                }

            }

        },1, frequency, TimeUnit.SECONDS);


        //应用关闭
//        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
//
//            logger.error("应用关闭了2");
//
//            if (endLogInfoMethod != null){
//                // 由于runLogInfo是静态方法，不需要实例对象，因此传入null作为调用者对象
//                try {
//                    endLogInfoMethod.invoke(null);
//                } catch (Exception e) {
//                    logger.error("应用关闭方法执行错误",e);
//                }
//            }
//        }));

//        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();
//        double cpuUsage = osBean.getSystemLoadAverage();
//        //cpu使用百分比
//        if (osBean.getSystemLoadAverage() != -1){
//            logger.error("cpuUsage:"+cpuUsage);
//        }

//        long currentTimeMillis = System.currentTimeMillis();
//        org.apache.skywalking.apm.network.language.agent.JVMMetric.Builder jvmBuilder = org.apache.skywalking.apm.network.language.agent.JVMMetric.newBuilder();
//        jvmBuilder.setTime(currentTimeMillis);
//        jvmBuilder.setCpu(CPUProvider.INSTANCE.getCpuMetric());
//        jvmBuilder.addAllMemory(MemoryProvider.INSTANCE.getMemoryMetricList());
//        jvmBuilder.addAllMemoryPool(MemoryPoolProvider.INSTANCE.getMemoryPoolMetricsList());
//        jvmBuilder.addAllGc(GCProvider.INSTANCE.getGCList());
//        JVMMetric jvmMetric = jvmBuilder.build();


    }


    void getJvmLoggerUtilClass(){

        if (runLogInfoMethod != null && endLogInfoMethod != null){
//            logger.error("已经成功加载方法");
            return;
        }

        try {
            Class<?> InterceptorInstanceLoaderClass = InterceptorInstanceLoader.class;
            Field field = InterceptorInstanceLoaderClass.getDeclaredField("EXTEND_PLUGIN_CLASSLOADERS");
            field.setAccessible(true);
            Map<ClassLoader, ClassLoader> map = (Map<ClassLoader, ClassLoader>) field.get(null);
//            logger.error("获取map对象"+map);

            ClassLoader classLoader = null;
            for (ClassLoader item : map.keySet()){
//                logger.error("item对象"+item);
                if (item.getClass().getName().contains("org.springframework.boot.loader.LaunchedURLClassLoader")){
                    classLoader =item;
                }
            }

            if (classLoader != null){
                jvmLoggerUtilClass = classLoader.loadClass("com.luke.sentry.sdk.utils.JvmLoggerUtil");
                if (jvmLoggerUtilClass != null){
                    logger.error("JvmLoggerUtil 加载成功");
                    runLogInfoMethod = jvmLoggerUtilClass.getDeclaredMethod("runLogInfo", double.class);
                    endLogInfoMethod = jvmLoggerUtilClass.getDeclaredMethod("endLogInfo");
//                    runLogInfoMethod.setAccessible(true);
//                    endLogInfoMethod.setAccessible(true);
                } else {
                    logger.error("JvmLoggerUtil 不存在");
                }
            }
        } catch (Exception e){
            logger.error("加载错误"+e);
        }

    }


    @Override
    public void shutdown() throws Throwable {
//        logger.error("应用关闭了");

        if (!collect){
//            logger.info("不采集");
            return;
        }

        if (endLogInfoMethod != null){
            // 由于runLogInfo是静态方法，不需要实例对象，因此传入null作为调用者对象
            try {
                endLogInfoMethod.invoke(null);
            } catch (Exception e) {
                logger.error("应用关闭方法执行错误",e);
            }
        }
    }


}