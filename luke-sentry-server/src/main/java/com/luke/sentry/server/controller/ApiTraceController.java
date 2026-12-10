package com.luke.sentry.server.controller;

import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.ApiReqQry;
import com.luke.sentry.server.entity.ApiTraceQry;
import com.luke.sentry.server.entity.SwkDetailQry;
import com.luke.sentry.server.entity.resp.ApiTraceDetail;
import com.luke.sentry.server.service.common.ApiTraceService;
import com.luke.sentry.server.service.common.UserContext;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/detail", note = "后端接口细查")
public class ApiTraceController {

    @Autowired
    private ApiTraceService traceService;

    @ApiRequest(value = "/reqQry", note = "请求明细查询")
    public PageResult<ApiTraceDetail> requestQuery(ApiReqQry qry) {
        return traceService.page(UserContext.get().getProjectKey(), qry);
    }

    @ApiRequest(value = "/swkTrace", note = "请求链路追踪")
    public ApiTraceDetail swkTrace(ApiTraceQry qry) {
        return traceService.trace(UserContext.get().getProjectKey(), qry);
    }

    @ApiRequest(value = "/swkDetail", note = "skywalking链路详情")
    public String swkDetail(SwkDetailQry qry) {
        return traceService.swkDetail(UserContext.get().getProjectKey(), qry);
    }
}
