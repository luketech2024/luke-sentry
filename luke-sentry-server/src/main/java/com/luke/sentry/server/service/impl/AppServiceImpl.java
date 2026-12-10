package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.service.AppService;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.storage.repository.InfluxTemplate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class AppServiceImpl implements AppService {

    private InfluxTemplate influxTemplate;

    @Autowired
    private EndPointService endPointService;

    @Override
    public List<String> getAppList(String projectKey, EndPointEnum pointEnum) {
        Set<String> dataBases = influxTemplate.getDataBases();
        List<String> appList = dataBases.stream().filter(f -> f.endsWith(pointEnum.name().toLowerCase()))
                .map(m -> endPointService.removePrefix(pointEnum, m))
                .collect(Collectors.toList());
        return appList;
    }

    @Override
    public Map<String, String> getApiList(String appName, EndPointEnum pointEnum) {
        Map<String, String> result = new HashMap<>();
        String databaseName = endPointService.getDatabaseName(pointEnum, appName);
        List<String> apiList = influxTemplate.influxBuild(databaseName).getAllTab();
        result.putAll(apiList.parallelStream().collect(Collectors.toConcurrentMap(k -> k, v -> influxTemplate.influxBuild(databaseName).last(v, "apiNote"))));
        return result;
    }
}
