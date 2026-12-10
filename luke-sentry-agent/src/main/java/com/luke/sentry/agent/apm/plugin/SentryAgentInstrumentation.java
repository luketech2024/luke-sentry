package com.luke.sentry.agent.apm.plugin;

import com.luke.sentry.sdk.utils.AppUtil;
import net.bytebuddy.description.method.MethodDescription;
import net.bytebuddy.description.type.TypeDescription;
import net.bytebuddy.matcher.ElementMatcher;
import net.bytebuddy.matcher.ElementMatchers;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.ConstructorInterceptPoint;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.DeclaredInstanceMethodsInterceptPoint;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.InstanceMethodsInterceptPoint;
import org.apache.skywalking.apm.agent.core.plugin.interceptor.enhance.ClassInstanceMethodsEnhancePluginDefine;
import org.apache.skywalking.apm.agent.core.plugin.match.ClassMatch;
import org.apache.skywalking.apm.agent.core.plugin.match.MethodAnnotationMatch;

/**
 * 核心业务接口拦截插件
 */
public class SentryAgentInstrumentation extends ClassInstanceMethodsEnhancePluginDefine {

    /**
     * 切面方法处理类
     */
    public static final String API_MONITOR_ANNOTATION_METHOD_INTERCEPTOR = "com.luke.sentry.agent.apm.plugin.SentryAgentInterceptor";

    @Override
    protected ClassMatch enhanceClass() {
        return MethodAnnotationMatch.byMethodAnnotationMatch(new String[]{AppUtil.API_MONITOR_ANNOTATION});
    }

    /**
     * 构造方法拦截点
     * @return
     */
    @Override
    public ConstructorInterceptPoint[] getConstructorsInterceptPoints() {
        return null;
    }

    /**
     * 实例对象方法拦截点
     * @return
     */
    @Override
    public InstanceMethodsInterceptPoint[] getInstanceMethodsInterceptPoints() {
        return new InstanceMethodsInterceptPoint[] { new DeclaredInstanceMethodsInterceptPoint() {

            /**
             * 拦截点
             * @return
             */
            @Override
            public ElementMatcher<MethodDescription> getMethodsMatcher() {
                return ElementMatchers.isAnnotatedWith(ElementMatchers.<TypeDescription>named(AppUtil.API_MONITOR_ANNOTATION));
            }

            /**
             * 切面处理器
             * @return
             */
            @Override
            public String getMethodsInterceptor() {
                return API_MONITOR_ANNOTATION_METHOD_INTERCEPTOR;
            }

            /**
             * 是否更改引用参数，默认：不更改
             * @return
             */
            @Override
            public boolean isOverrideArgs() {
                return false;
            }
        }
        };
    }
}
