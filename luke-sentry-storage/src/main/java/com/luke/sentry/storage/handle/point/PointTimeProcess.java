package com.luke.sentry.storage.handle.point;

import com.luke.sentry.storage.annotation.PointTime;
import com.luke.sentry.storage.annotation.PointWarp;
import java.lang.reflect.Field;
import java.util.Date;
import cn.hutool.core.lang.Pair;

public class PointTimeProcess extends AbstractPointProcess {

    public PointTimeProcess() {
        super(PointTime.class);
    }

    @Override
    public PointWarp work(PointWarp pointWarp, Pair<Field, Object> fieldObj) {
        if (fieldObj.getValue() instanceof Date) {
            pointWarp.setTime((Date) fieldObj.getValue());
        } else if (fieldObj.getValue() instanceof Long) {
            pointWarp.setTime((Long) fieldObj.getValue());
        } else {
            pointWarp.setTime(0L);
        }
        PointTime pointTime = fieldObj.getKey().getAnnotation(PointTime.class);
        pointWarp.setTimeUnit(pointTime.unit());
        return pointWarp;
    }
}
