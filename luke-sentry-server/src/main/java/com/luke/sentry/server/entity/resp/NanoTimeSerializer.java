package com.luke.sentry.server.entity.resp;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.parser.DefaultJSONParser;
import com.alibaba.fastjson.parser.deserializer.ObjectDeserializer;
import java.lang.reflect.Type;

public class NanoTimeSerializer implements ObjectDeserializer {

    @Override
    public <T> T deserialze(DefaultJSONParser parser, Type type, Object fieldName) {
        String dateStr = String.valueOf(parser.parse());
        int startIdx = dateStr.indexOf(".");
        int endIdx = dateStr.indexOf("+");
        return (T)DateUtil.parse(dateStr.substring(0, startIdx) + dateStr.substring(endIdx), DatePattern.UTC_WITH_ZONE_OFFSET_FORMAT);
    }

    @Override
    public int getFastMatchToken() {
        return 0;
    }
}
