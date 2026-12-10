package com.luke.sentry.agent.apm.plugin;

import com.luke.sentry.sdk.ApiEntity;
import com.luke.sentry.sdk.annotation.Api;
import com.luke.sentry.sdk.annotation.HttpMonitor;
import com.luke.sentry.sdk.event.EventObject;
import com.luke.sentry.sdk.event.SentryEventType;
import com.luke.sentry.sdk.report.SentryReporter;
import com.luke.sentry.sdk.utils.ExceptionUtil;
import com.luke.sentry.sdk.utils.JsonUtil;
import com.luke.sentry.sdk.utils.UrlPathMatcher;
import java.lang.reflect.Method;
import java.util.Arrays;
import java.util.Date;
import javax.servlet.http.HttpServletRequest;
import org.apache.skywalking.apm.agent.core.context.ContextManager;
import org.apache.skywalking.apm.agent.core.context.trace.AbstractSpan;
import org.apache.skywalking.apm.agent.core.logging.api.ILog;
import org.apache.skywalking.apm.agent.core.logging.api.LogManager;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.EnhancedInstance;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.InstanceMethodsAroundInterceptor;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.MethodInterceptResult;
import org.apache.skywalking.apm.util.StringUtil;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.web.server.ServerWebExchange;

/**
 * http接口拦截处理器
 */
public class HttpAgentInterceptor implements InstanceMethodsAroundInterceptor {

    private static final ILog logger = LogManager.getLogger(HttpAgentInterceptor.class);

    private static ThreadLocal<ApiEntity> apiEntityThreadLocal = new ThreadLocal<>();

    public static final UrlPathMatcher pathMatcher = new UrlPathMatcher();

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
        try {
            String path = getRequestPath(objects);
            logger.debug("进入方法：" + method.getName() + ", 请求path：" + path);
            if (!StringUtil.isEmpty(path)) {
                HttpMonitor annotation = method.getAnnotation(HttpMonitor.class);
                Api hitApi = Arrays.stream(annotation.value()).filter(f -> pathMatcher.match(f.url(), path)).findFirst().orElse(null);
                if (hitApi != null) {
                    ApiEntity apiEntity = new ApiEntity();
                    apiEntity.setObtainArgs(annotation.obtainArgs());
                    apiEntity.setObtainReturn(annotation.obtainReturn());
                    apiEntity.setTargetApi(hitApi.url());
                    apiEntity.setEntryTime(new Date());
                    apiEntity.setApiNote(hitApi.note());
                    try {
                        ContextManager.createLocalSpan(apiEntity.getApiNote());
                        apiEntity.setTraceID(ContextManager.getGlobalTraceId());
                        if (apiEntity.isObtainArgs()) {
                            apiEntity.setArgs(JsonUtil.toJsonString(objects));
                        }
                    } catch (Throwable e) {}
                    apiEntityThreadLocal.set(apiEntity);
                } else {
                    ContextManager.createLocalSpan(path);
                }
            } else {
                ContextManager.createLocalSpan(method.getDeclaringClass().getName() + "." + method.getName());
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
                apiEntityThreadLocal.get().setOutTime(new Date());
                apiEntityThreadLocal.get().setElpasedTime(apiEntityThreadLocal.get().getOutTime().getTime() - apiEntityThreadLocal.get().getEntryTime().getTime());
                apiEntityThreadLocal.get().setSuccessed(true);
                try {
                    if (apiEntityThreadLocal.get().isObtainReturn()) {
                        apiEntityThreadLocal.get().setReturnVal(JsonUtil.toJsonString(o));
                    }
                } catch (Throwable e) {}
                doFinal();
            }
        } catch (Throwable e) {
            try {
                logger.error("SentryAgent afterMethod: " + method.getName(), e);
            } catch (Throwable exception){}
        } finally {
            try {
                ContextManager.stopSpan();
            } catch (Throwable e) {}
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
                apiEntityThreadLocal.get().setOutTime(new Date());
                apiEntityThreadLocal.get().setElpasedTime(apiEntityThreadLocal.get().getOutTime().getTime() - apiEntityThreadLocal.get().getEntryTime().getTime());
                apiEntityThreadLocal.get().setSuccessed(false);
                apiEntityThreadLocal.get().setFailureReason(ExceptionUtil.toString(throwable));
                doFinal();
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
            if (apiEntityThreadLocal != null) {
                SentryReporter.report(new EventObject(SentryEventType.api_invoke, apiEntityThreadLocal.get()));
                apiEntityThreadLocal.remove();
            }
        } catch (Throwable e) {
            logger.error("监控数据上传异常，原因：", e);
        }
    }

    public static String getRequestPath(Object[] objects) {
        String path = null;
        try {
            for (Object object : objects) {
                if (object instanceof HttpServletRequest) {
                    HttpServletRequest request = (HttpServletRequest) object;
                    path = request.getRequestURI();
                    break;
                }
                if (object instanceof ServerHttpRequest) {
                    ServerHttpRequest request = (ServerHttpRequest) object;
                    path = request.getURI().getPath();
                    break;
                }
                if (object instanceof ServerWebExchange) {
                    ServerWebExchange request = (ServerWebExchange) object;
                    path = request.getRequest().getPath().value();
                }
            }
        } catch (Exception e) {
            logger.warn("获取监控的请求URL异常，原因：", e.getMessage());
        }
        return path;
    }
}
