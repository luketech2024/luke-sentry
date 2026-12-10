package com.luke.sentry.storage.handle.point;

import com.luke.sentry.storage.annotation.PointTag;
import com.luke.sentry.storage.annotation.PointWarp;
import java.lang.reflect.Field;
import cn.hutool.core.lang.Pair;

public class PointTagProcess extends AbstractPointProcess {

    public PointTagProcess() {
        super(PointTag.class);
    }

    @Override
    public PointWarp work(PointWarp pointWarp, Pair<Field, Object> fieldObj) {
        pointWarp.addTag(fieldObj.getKey().getName(), String.valueOf(fieldObj.getValue()));
        return pointWarp;
    }
}
