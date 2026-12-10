package com.luke.sentry.storage.handle.point;

import cn.hutool.core.lang.Pair;
import com.luke.sentry.storage.annotation.PointWarp;
import java.lang.annotation.Annotation;
import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public abstract class AbstractPointProcess {

    /**
     * 全局Point Key
     */
    // 类变量用于存储所有自定义influxDB注解与set的映射关系
    protected static final Map<Class<? extends Annotation>, Set<String>> globalPointKey = new ConcurrentHashMap<>();

    /**
     * 指定注解
     */
    protected Class<? extends Annotation> annotationCls;

    public AbstractPointProcess() {}

    // 拿一个AbstractPointProcess的实现类PointFieldProcess来举例，PointFieldProcess构造方法中调用了super(PointField.class)用于构造父类对象，其中PointField为注解
    public AbstractPointProcess(Class<? extends Annotation> annotationClass) {
        this.annotationCls = annotationClass;
        globalPointKey.put(annotationClass, new HashSet<>());
    }

    public abstract PointWarp work(PointWarp pointWarp, Pair<Field, Object> fieldObj);

    /**
     * 条件限定
     * @param field
     * @return
     */
    public boolean condition(Field field) {
        // 获取field属性的全限定名，包括类型名和field
        String fieldName = getFullFieldName(field);
        Set<String> keySet = globalPointKey.get(getAnnotationCls());
        if (keySet.contains(fieldName)) {
            return true;
        } else {
            // 如果此元素上存在指定的注释类型，则此方法返回该元素的注释，否则返回null。
            boolean match = field.getAnnotation(this.getAnnotationCls()) != null;
            if (match) {
                keySet.add(fieldName);
                return true;
            } else {
                return false;
            }
        }
    }

    public Class<? extends Annotation> getAnnotationCls() {
        return annotationCls;
    }

    protected String getFullFieldName(Field field) {
        return field.getDeclaringClass().getTypeName() + "." + field.getName();
    }

}
