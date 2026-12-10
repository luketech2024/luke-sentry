package com.luke.sentry.sdk.utils;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.util.stream.Stream;

public class JsonUtil {

    private static final ObjectMapper objMapper = new ObjectMapper();

    public static String toJsonString(Object obj) {
        String jsonStr = null;
        try {
            jsonStr = objMapper.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            e.printStackTrace();
        }
        return jsonStr;
    }
}
