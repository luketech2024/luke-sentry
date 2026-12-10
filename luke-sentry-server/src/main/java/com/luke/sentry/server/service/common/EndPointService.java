package com.luke.sentry.server.service.common;

import com.luke.sentry.server.entity.EndPointEnum;
import org.springframework.stereotype.Component;

@Component
public class EndPointService {

    private static String delimiter = "_";

    public String getDatabaseName(EndPointEnum endPointEnum, String prefix) {
        return prefix + delimiter + endPointEnum.name().toLowerCase();
    }

    public String removePrefix(EndPointEnum endPointEnum, String name) {
        return name.replace(delimiter + endPointEnum.name().toLowerCase(), "");
    }
}
