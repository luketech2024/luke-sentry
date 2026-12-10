package com.luke.sentry.server.listener;

import cn.hutool.core.util.ReflectUtil;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.invoker.ApiInvoker;
import com.luke.sentry.server.invoker.ApiProvider;
import java.lang.reflect.Method;
import java.util.Arrays;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.BeanFactoryUtils;
import org.springframework.boot.context.event.ApplicationStartedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.stereotype.Component;

/**
 * 服务启动成功后监听
 */
@Component
@Slf4j
public class StartedListener implements ApplicationListener<ApplicationStartedEvent> {

    @Override
    public void onApplicationEvent(ApplicationStartedEvent event) {
        String[] beanNames = BeanFactoryUtils.beanNamesForAnnotationIncludingAncestors(event.getApplicationContext(), ApiController.class);
        Arrays.stream(beanNames).parallel().map(m -> event.getApplicationContext().getBean(m)).forEach(bean -> {
            ApiController controller = bean.getClass().getAnnotation(ApiController.class);
            String basePath = controller.urlPath();
            Method[] methods = ReflectUtil.getPublicMethods(bean.getClass());
            for (Method method : methods) {
                if (method.isAnnotationPresent(ApiRequest.class)) {
                    ApiRequest apiRequest = method.getAnnotation(ApiRequest.class);
                    String path = basePath + apiRequest.value();
                    ApiProvider.addProvider(path, new ApiInvoker(bean, method));
                    log.info("接口说明：{}，访问路径：{}，控制器：{}", controller.note() + "-" + apiRequest.note(), path, fullMethodName(method));
                }
            }
        });
    }

    private String fullMethodName(Method method) {
        return method.getDeclaringClass().getTypeName() + "#" + method.getName();
    }
}
