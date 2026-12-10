package com.luke.sentry.server.controller;

import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.AppBaseQuery;
import com.luke.sentry.server.entity.KubePodInfo;
import com.luke.sentry.server.entity.PodBaseQuery;
import com.luke.sentry.server.service.K8sService;
import com.luke.sentry.server.service.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.Map;

@Slf4j
@ApiController(urlPath = "/api/k8s", note = "数据统计")
public class K8sController {

    @Autowired
    private K8sService k8sService;

    @ApiRequest(value = "/podInfo", note = "获取Pod容器信息")
    public KubePodInfo getPodInfo(AppBaseQuery query) {
        return k8sService.getPodInfo(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/pod/cpuUsage", note = "获取Pod容器CPU使用率")
    public Map<String, String> getCpuUsage(PodBaseQuery query) {
        return k8sService.getCpuUsage(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/pod/memoryUsage", note = "获取Pod容器内存使用率")
    public Map<String, String> getMemoryUsage(PodBaseQuery query) {
        return k8sService.getMemoryUsage(UserContext.get().getProjectKey(), query);
    }

}
