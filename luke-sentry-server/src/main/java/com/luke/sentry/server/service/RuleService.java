package com.luke.sentry.server.service;

import com.luke.sentry.server.entity.ApiExcepRule;
import java.util.List;

public interface RuleService {

   boolean addRule(ApiExcepRule rule);

   List<ApiExcepRule> getRuleList(String appName, String apiName);

   <T> List<T> match(List<T> list, ApiExcepRule excepRule);
}
