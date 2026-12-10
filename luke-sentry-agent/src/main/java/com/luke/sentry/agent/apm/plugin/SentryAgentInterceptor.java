package com.luke.sentry.agent.apm.plugin;

import com.luke.sentry.sdk.ApiEntity;
import com.luke.sentry.sdk.annotation.ApiMonitor;
import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryEventType;
import com.luke.sentry.sdk.report.SentryReporter;
import com.luke.sentry.sdk.utils.ExceptionUtil;
import com.luke.sentry.sdk.utils.JsonUtil;
import java.lang.reflect.Method;
import java.util.Date;
import java.util.Stack;
import org.apache.skywalking.apm.agent.core.context.ContextManager;
import org.apache.skywalking.apm.agent.core.context.trace.AbstractSpan;
import org.apache.skywalking.apm.agent.core.logging.api.ILog;
import org.apache.skywalking.apm.agent.core.logging.api.LogManager;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.EnhancedInstance;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.InstanceMethodsAroundInterceptor;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.MethodInterceptResult;

/**
 * 核心业务接口拦截处理器
 */
public class SentryAgentInterceptor implements InstanceMethodsAroundInterceptor {

    private static final ILog logger = LogManager.getLogger(SentryAgentInterceptor.class);

    private static ThreadLocal<Stack<ApiEntity>> apiEntityThreadLocal = new ThreadLocal<>();

    /**
     * 方法进入拦截
     * @param enhancedInstance
     * @param method
     * @param objects
     * @param classes
     * @param methodInterceptResult
     * @throws Throwable
     */
    @Override
    public void beforeMethod(EnhancedInstance enhancedInstance, Method method, Object[] objects, Class<?>[] classes, MethodInterceptResult methodInterceptResult) throws Throwable {
        logger.debug("进入方法：" + method.getName());
        try {
            ApiEntity apiEntity = new ApiEntity();
            apiEntity.setTargetApi(method.getDeclaringClass().getName().concat(".").concat(method.getName()));
            apiEntity.setEntryTime(new Date());
            ApiMonitor annotation = method.getAnnotation(ApiMonitor.class);
            apiEntity.setObtainArgs(annotation.obtainArgs());
            apiEntity.setObtainReturn(annotation.obtainReturn());
            apiEntity.setApiNote(annotation.note());
            try {
                ContextManager.createLocalSpan(apiEntity.getApiNote());
                apiEntity.setTraceID(ContextManager.getGlobalTraceId());
                if (apiEntity.isObtainArgs()) {
                    apiEntity.setArgs(JsonUtil.toJsonString(objects));
                }
            } catch (Throwable e){}
            if (apiEntityThreadLocal.get() != null) {
                apiEntityThreadLocal.get().push(apiEntity);
            } else {
                Stack<ApiEntity> entityStack = new Stack<>();
                entityStack.push(apiEntity);
                apiEntityThreadLocal.set(entityStack);
            }
        } catch (Throwable e) {
            try {
                logger.error("SentryAgent beforeMethod: " + method.getName(), e);
            } catch (Throwable exception){}
        }
    }

    /**
     * 方法返回拦截
     * @param enhancedInstance
     * @param method
     * @param objects
     * @param classes
     * @param o
     * @return
     * @throws Throwable
     */
    @Override
    public Object afterMethod(EnhancedInstance enhancedInstance, Method method, Object[] objects, Class<?>[] classes, Object o) throws Throwable {
        try {
            if (apiEntityThreadLocal != null && apiEntityThreadLocal.get() != null) {
                ApiEntity apiEntity = apiEntityThreadLocal.get().peek();
                if (apiEntity.isSuccessed()) {
                    logger.debug("方法返回拦截：" + method.getName());
                    apiEntity.setOutTime(new Date());
                    apiEntity.setElpasedTime(apiEntity.getOutTime().getTime() - apiEntity.getEntryTime().getTime());
                    apiEntity.setSuccessed(true);
                    try {
                        if (apiEntity.isObtainReturn()) {
                            apiEntity.setReturnVal(JsonUtil.toJsonString(o));
                        }
                        ContextManager.stopSpan();
                    } catch (Throwable e) {}
                }
                doFinal();
            }
        } catch (Throwable e) {
            try {
                logger.error("SentryAgent afterMethod: " + method.getName(), e);
            } catch (Throwable exception){}
        }
        return o;
    }

    /**
     * 方法调用异常拦截
     * @param enhancedInstance
     * @param method
     * @param objects
     * @param classes
     * @param throwable
     */
    @Override
    public void handleMethodException(EnhancedInstance enhancedInstance, Method method, Object[] objects, Class<?>[] classes, Throwable throwable) {
        try {
            if (apiEntityThreadLocal != null && apiEntityThreadLocal.get() != null) {
                ApiEntity apiEntity = apiEntityThreadLocal.get().peek();
                logger.debug("方法异常拦截：" + method.getName());
                apiEntity.setOutTime(new Date());
                apiEntity.setElpasedTime(apiEntity.getOutTime().getTime() - apiEntity.getEntryTime().getTime());
                apiEntity.setSuccessed(false);
                apiEntity.setFailureReason(ExceptionUtil.toString(throwable));
                AbstractSpan abstractSpan = ContextManager.activeSpan().errorOccurred();
                ContextManager.stopSpan(abstractSpan);
            }
        } catch (Throwable e) {
            try {
                logger.error("SentryAgent handleMethodException: " + method.getName(), e);
            } catch (Throwable exception){}
        }
    }

    private void doFinal() {
        try {
            if (apiEntityThreadLocal != null && apiEntityThreadLocal.get() != null) {
                ApiEntity apiEntity = apiEntityThreadLocal.get().pop();
                SentryReporter.report(new EventObject(SentryEventType.api_invoke, apiEntity));
                if (apiEntityThreadLocal.get().isEmpty()) {
                    apiEntityThreadLocal.remove();
                }
            }
        } catch (Throwable e) {
            logger.error("监控数据上传异常，原因：", e);
        }
    }
}
