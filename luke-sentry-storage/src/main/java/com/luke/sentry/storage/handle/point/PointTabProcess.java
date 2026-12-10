package com.luke.sentry.storage.handle.point;

import cn.hutool.core.lang.Pair;
import com.luke.sentry.storage.annotation.PointTab;
import com.luke.sentry.storage.annotation.PointWarp;
import java.lang.reflect.Field;

public class PointTabProcess extends AbstractPointProcess {

    public PointTabProcess() {
        super(PointTab.class);
    }

    @Override
    public PointWarp work(PointWarp pointWarp, Pair<Field, Object> fieldObj) {
        if (fieldObj.getValue() != null) {
            String val = String.valueOf(fieldObj.getValue());
            PointTab tab = fieldObj.getKey().getAnnotation(PointTab.class);
            val = tab.prefix().concat(val).concat(tab.suffix());
            pointWarp.setTabStr(val);
        }
        return pointWarp;
    }
}
