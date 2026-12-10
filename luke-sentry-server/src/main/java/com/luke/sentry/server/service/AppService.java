package com.luke.sentry.server.service;

import com.luke.sentry.server.entity.EndPointEnum;
import java.util.List;
import java.util.Map;

public interface AppService {

    List<String> getAppList(String projectKey, EndPointEnum pointEnum);

    Map<String, String> getApiList(String appName, EndPointEnum pointEnum);
}
