package com.luke.sentry.server.controller;

import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.UserDetailQuery;
import com.luke.sentry.server.entity.front.FrontMetaEntity;
import com.luke.sentry.server.entity.request.AdvancedReq;
import com.luke.sentry.server.entity.request.UserListReq;
import com.luke.sentry.server.entity.resp.UserListResp;
import com.luke.sentry.server.service.common.UserActionService;
import com.luke.sentry.server.service.common.UserContext;
import java.util.List;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/userAction", note = "用户行为接口")
public class UserActionController {

    @Autowired
    private UserActionService userActionService;

    @ApiRequest(value = "/list", note = "用户列表")
    public PageResult<UserListResp> list(UserListReq req) {
        return userActionService.uvCount(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/detail", note = "用户细查")
    public List<FrontMetaEntity> detail(UserDetailQuery query) {
        return userActionService.detailQuery(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/advanced/search", note = "用户高级查询")
    public PageResult<UserListResp> advanced(AdvancedReq req) {
        return userActionService.advancedSearch(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/advanced/detail", note = "高级查询明细")
    public List<FrontMetaEntity> advancedDetail(AdvancedReq req) {
        return userActionService.advancedDetail(UserContext.get().getProjectKey(), req);
    }
}
