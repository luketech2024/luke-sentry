package com.luke.sentry.server.service.impl;

import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import com.luke.sentry.server.entity.BackAppBanner;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.FrontAppBanner;
import com.luke.sentry.server.service.K8sService;
import com.luke.sentry.server.service.common.*;
import com.luke.sentry.server.util.AsyncExecutor;
import com.luke.sentry.storage.entity.AppList;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
@Slf4j
public class AppViewService {

    @Autowired
    private AppListService appListService;

    @Autowired
    private ExcepRuleService excepRuleService;

    @Autowired
    private AlerterRuleService alerterRuleService;

    @Autowired
    private AlerterThresholdService alerterThresholdService;

    @Autowired
    private K8sService k8sService;

    /**
     * 后端应用Banner
     *
     * @param projectKey
     * @return
     */
    public List<BackAppBanner> backAppBanner(String projectKey) {
        List<BackAppBanner> banners = Collections.synchronizedList(new ArrayList<>());
        List<AppList> appList = appListService.list(projectKey, EndPointEnum.BACK);
        appList.parallelStream().forEach(app -> {
            BackAppBanner appBanner = new BackAppBanner();
            appBanner.setAppName(app.getAppName());
            appBanner.setAppNote(app.getAppNote());
            try {
                CompletableFuture<Integer> apiTotalFuture = CompletableFuture.supplyAsync(() -> {
                    Map<String, String> apiList = appListService.getApiList(projectKey, app.getAppName());
                    return apiList.size();
                }, AsyncExecutor.executor).exceptionally(e -> 0);
                CompletableFuture<Integer> expRuleTotalFuture = CompletableFuture.supplyAsync(() -> {
                    return excepRuleService.countByApp(app.getAppName());
                }, AsyncExecutor.executor).exceptionally(e -> 0);
                CompletableFuture<Integer> alterRuleTotalFuture = CompletableFuture.supplyAsync(() -> {
                    Integer alt1 = alerterRuleService.countByApp(app.getAppName());
                    Integer alt2 = alerterThresholdService.countByApp(app.getAppName());
                    return alt1 + alt2;
                }, AsyncExecutor.executor).exceptionally(e -> 0);
                // 今日活跃实例统计
                appBanner.setActiveInstance(getActiveInstance(projectKey, app.getAppName()));
                appBanner.setExpRuleTotal(expRuleTotalFuture.get());
                appBanner.setAlterRuleTotal(alterRuleTotalFuture.get());
                appBanner.setApiTotal(apiTotalFuture.get());
            } catch (Exception e) {
                log.error("应用视图统计异常，原因：", e);
            }
            banners.add(appBanner);
        });
        if(!banners.isEmpty() && banners.size() > 1) {
            // 排序规则
            banners.sort((a, b) -> {
                long valA = a.getApiTotal();
                long valB = b.getApiTotal();
                if (valA > valB) {
                    return -1;
                } else if (valA == valB) {
                    return a.getAppName().compareTo(b.getAppName());
                } else {
                    return 1;
                }
            });
        }
        return banners;
    }

    public int getActiveInstance(String projectKey, String appName) {
        DateTime start = DateUtil.beginOfDay(new Date());
        DateTime end = DateUtil.endOfDay(new Date());
        try {
            Map<String, String> podList = k8sService.getPodList(projectKey, appName, start.getTime() / 1000, end.getTime() / 1000);
            return podList == null ? 0 : podList.size();
        } catch (Exception e) {
            log.error("统计应用活跃实例数出错", e);
            return 0;
        }
    }

    /**
     * 前端应用Banner
     *
     * @param projectKey
     * @return
     */
    public FrontAppBanner frontAppBanner(String projectKey) {
        FrontAppBanner appBanner = new FrontAppBanner();
        List<AppList> appList = appListService.list(projectKey, EndPointEnum.FRONT);
        if (appList != null && appList.size() > 0) {
            appBanner.setAppTotal(appList.size());
            appBanner.setAndroidAppTotal(appList.stream().filter(f -> "Android".equalsIgnoreCase(f.getTags())).collect(Collectors.toList()).size());
            appBanner.setMinAppTotal(appList.stream().filter(f -> "minApp".equalsIgnoreCase(f.getTags())).collect(Collectors.toList()).size());
            appBanner.setH5AppTotal(appBanner.getAppTotal() - appBanner.getAndroidAppTotal() - appBanner.getMinAppTotal());
        }
        return appBanner;
    }

}
