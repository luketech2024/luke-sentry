package com.luke.sentry.server.controller;

import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.BackAppBanner;
import com.luke.sentry.server.entity.FrontAppBanner;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.server.service.impl.AppViewService;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 应用视图
 */
@Slf4j
@ApiController(urlPath = "/api/appView", note = "应用视图")
public class AppViewController {

    @Autowired
    private AppViewService appViewService;

    @ApiRequest(value = "/back/banner", note = "后端应用视图")
    public List<BackAppBanner> backApp(){
        // 获取当前业务,所有后端应用
        return appViewService.backAppBanner(UserContext.get().getProjectKey());
    }

    @ApiRequest(value = "/front/banner", note = "前端应用视图")
    public FrontAppBanner frontApp(){
        return appViewService.frontAppBanner(UserContext.get().getProjectKey());
    }
}
