package com.luke.sentry.storage.handle;

import cn.hutool.core.util.ReflectUtil;
import com.luke.sentry.storage.annotation.PointWarp;
import com.luke.sentry.storage.handle.point.*;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import cn.hutool.core.lang.Pair;
import org.apache.commons.lang3.StringUtils;
import org.influxdb.dto.BatchPoints;
import org.influxdb.dto.Point;

public class PointHandler {

    /**
     * 处理列表
     */
    private static List<AbstractPointProcess> pointProcesses = new ArrayList<>();

    static {
        pointProcesses.add(new PointTabProcess());
        pointProcesses.add(new PointTimeProcess());
        pointProcesses.add(new PointTagProcess());
        pointProcesses.add(new PointFieldProcess());
    }

    /**
     * 构建Point
     * @param obj
     * @return
     */
    public static Point build(Object obj) {
        PointWarp pointWarp = process(obj);
        // 组装Point
        if (pointWarp != null || StringUtils.isNotBlank(pointWarp.getTabStr())) {
            return pointWarp.getPoint();
        }
        return null;
    }

    public static void build(Object obj, BatchPoints.Builder builder) {
        PointWarp pointWarp = process(obj);
        if (pointWarp != null || StringUtils.isNotBlank(pointWarp.getTabStr())) {
            builder.precision(pointWarp.getTimeUnit());
            builder.point(pointWarp.getPoint());
        }
    }

    /**
     * 将Object对象转换为Point对象
     * @param obj
     * @return
     */
    public static PointWarp process(Object obj) {
        // 提取对象属性
        Field[] fields = ReflectUtil.getFields(obj.getClass());
        PointWarp pointWarp = new PointWarp();
        // 判断每个属性是tag、field、time还是tab(measurement)
        for (Field field : fields) {
            // 遍历pointProcesses链表，显然每个元素均实现了AbstractPointProcess。pointProcesses为List<AbstractPointProcess>类型，即链表中每个元素均为AbstractPointProcess类型，则f也为AbstractPointProcess类型
            // 遍历pointProcesses链表，若元素满足调用condition(field)返回true，则执行p -> p.work(pointWarp, new Pair<>(field, ReflectUtil.getFieldValue(obj, field)))
            pointProcesses.stream().filter(f -> f.condition(field))// f.condition(field)作用是判断修饰field的注解与f（AbstractPointProcess实现类）对应处理的注解是否一致
                    .forEach(p -> p.work(pointWarp, new Pair<>(field, ReflectUtil.getFieldValue(obj, field))));// Pair对象实际上就是一个键值对，通常使用getKey()与getValue()方法获取键或者值
        }
        return pointWarp;
    }
}
