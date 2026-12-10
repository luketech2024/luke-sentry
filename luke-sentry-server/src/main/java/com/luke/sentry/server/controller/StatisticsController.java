package com.luke.sentry.server.controller;

import cn.hutool.core.util.ReflectUtil;
import com.luke.sentry.server.annotation.ApiController;
import com.luke.sentry.server.annotation.ApiRequest;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.server.entity.request.*;
import com.luke.sentry.server.entity.resp.*;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.server.service.common.StatisticsService;
import com.luke.sentry.server.service.common.UserContext;
import com.luke.sentry.storage.entity.AppList;

import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;

import io.netty.handler.codec.http.FullHttpResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

@Slf4j
@ApiController(urlPath = "/api/statistics", note = "数据统计")
public class StatisticsController {

    @Autowired
    private StatisticsService service;

    @Autowired
    private AppListService appListService;

    @ApiRequest(value = "/back/realTime", note = "后端今日实时数据")
    public List<ApiMonitorToday> realTime(AppRealTimeQry qry) {
        final List<ApiMonitorToday> apiMonitorTodayList = Collections.synchronizedList(new ArrayList<>());
        String projectKey = UserContext.get().getProjectKey();
        if (Constants.any.equals(qry.getAppName())) {
            List<AppList> appLists = appListService.list(projectKey, EndPointEnum.BACK);
            appLists.parallelStream().forEach(f -> apiMonitorTodayList.addAll(service.today(projectKey, f.getAppName())));
        } else {
            apiMonitorTodayList.addAll(service.today(projectKey, qry.getAppName()));
        }
        if(!apiMonitorTodayList.isEmpty() && apiMonitorTodayList.size() > 1) {
            // 排序规则
            apiMonitorTodayList.sort((a, b) -> {
                long valA = Long.valueOf(ReflectUtil.getFieldValue(a, qry.getOrderBy()).toString());
                long valB = Long.valueOf(ReflectUtil.getFieldValue(b, qry.getOrderBy()).toString());
                if (valA > valB) {
                    return -1;
                } else if (valA == valB) {
                    return a.getApiName().compareTo(b.getApiName());
                } else {
                    return 1;
                }
            });
        }
        return apiMonitorTodayList;
    }

    @ApiRequest(value = "/front/realTime", note = "前端今日实时数据")
    public List<FrontMonitorToday> frontRealTime(AppRealTimeQry qry) {
        List<FrontMonitorToday> resultList = Collections.synchronizedList(new ArrayList<>());
        String projectKey = UserContext.get().getProjectKey();
        if (Constants.any.equals(qry.getAppName())) {
            List<AppList> appLists = appListService.list(projectKey, EndPointEnum.FRONT);
            appLists.parallelStream().forEach(app -> {
                FrontMonitorToday frontMonitorToday = service.frontToday(projectKey, app.getAppName());
                frontMonitorToday.setAppName(app.getAppName());
                frontMonitorToday.setAppNote(app.getAppNote());
                frontMonitorToday.setTags(app.getTags());
                resultList.add(frontMonitorToday);
            });
        } else {
            AppList app = appListService.getAppByName(qry.getAppName());
            FrontMonitorToday frontMonitorToday = service.frontToday(projectKey, app.getAppName());
            frontMonitorToday.setAppName(app.getAppName());
            frontMonitorToday.setAppNote(app.getAppNote());
            frontMonitorToday.setTags(app.getTags());
            resultList.add(frontMonitorToday);
        }
        if(!resultList.isEmpty() && resultList.size() > 1) {
            // 排序规则
            resultList.sort((a, b) -> {
                BigDecimal valA = new BigDecimal(ReflectUtil.getFieldValue(a, qry.getOrderBy()).toString());
                BigDecimal valB = new BigDecimal(ReflectUtil.getFieldValue(b, qry.getOrderBy()).toString());
                int compareVal = valA.compareTo(valB);
                if (compareVal == 1) {
                    return -1;
                } else if (compareVal == 0) {
                    return a.getAppName().compareTo(b.getAppName());
                } else {
                    return 1;
                }
            });
        }
        return resultList;
    }

    @ApiRequest(value = "/back/ApiIndexQuery", note = "后端接口指标统计")
    public Map<String, String> indexQuery(ApiIndexQuery query){
        return service.apiStatistics(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/back/apiOverview", note = "后端接口概览统计")
    public Map<String, String> apiOverview(ApiOverviewReq req) {
        return service.apiOverview(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/front/appOverview", note = "前端应用概览统计")
    public List<FrontOverview> frontOverview(FrontOverviewReq req) {
        return service.frontOverview(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/front/indexQuery", note = "前端指标统计")
    public Map<String, String> frontIndexQuery(FrontIndexQuery query){
        return service.frontStatistics(UserContext.get().getProjectKey(), query);
    }

//    @ApiRequest(value = "/front/cityTop", note = "访问用户城市排行")
//    public Map<String, Integer> cityTop(UserCityQuery query) {
//        return service.userCityStatistics(UserContext.get().getProjectKey(), query);
//    }

    @ApiRequest(value = "/front/topQuery", note = "前端Top统计")
    public List<TopEntity> topQuery(FrontTopQuery query){
        return service.frontTopQuery(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/highJsError", note = "前端高频js错误统计")
    public List<JsErrorResp> highJsError(HighJsErrorReq query) {
        return service.highJsErrorQuery(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/apiInvokerErrorTop", note = "前端Api调用错误统计")
    public List<ApiInvokerErrorResp> apiInvokerErrorTop(FrontTopQuery query) {
        return service.apiInvokerErrorTop(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/resourceErrorTop", note = "前端错误资源统计")
    public List<ResourceErrorResp> resourceErrorTop(FrontTopQuery query) {
        return service.resourceErrorTop(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/pageTimeConsumingQuery", note = "前端页面加载耗时区间查询")
    public List<Long> pageTimeConsumingQuery(TimeConsumingReq req) {
        return service.timeConsumingQuery(UserContext.get().getProjectKey(), req, FrontAgentType.PAGE_LOADER, "load");
    }

    @ApiRequest(value = "/front/apiTimeConsumingQuery", note = "前端Api请求耗时区间查询")
    public List<Long> apiTimeConsumingQuery(TimeConsumingReq req) {
        return service.timeConsumingQuery(UserContext.get().getProjectKey(), req, FrontAgentType.API_INVOKE, "loadTime");
    }

    @ApiRequest(value = "/front/apiInvokerAnalysis", note = "前端接口性能分析")
    public List<ApiInvokerAnalysisResp> apiInvokerAnalysis(FrontBaseQuery query) {
        return service.apiInvokerAnalysis(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/healthMonitoring", note = "前端应用健康监测")
    public HealthMonitoringResp healthMonitoring(FrontOverviewReq query) {
        return service.healthMonitoring(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/jsErrorDetail", note = "前端js错误详情")
    public JsErrorDetailResp jsErrorDetail(JsErrorDetailReq query) {
        return service.jsErrorDetail(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/customEventType", note = "前端获取自定义事件类型")
    public Map<String, String> customEventType(CustomEventTypeReq query){
        return service.customEventType(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/customEvent", note = "前端自定义事件发生次数统计")
    public Map<String, String> customEvent(CustomEventReq query){
        return service.customEvent(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/addCustomEvent", note = "前端添加用户绑定埋点信息")
    public boolean addCustomEvent(AddCustomEventReq req){
        return service.addCustomEvent(req);
    }

    @ApiRequest(value = "/front/deleteCustomEvent", note = "前端删除用户绑定埋点信息")
    public boolean deleteCustomEvent(List<Long> ids){
        return service.deleteCustomEvent(ids);
    }

    @ApiRequest(value = "/front/queryCustomEvent", note = "前端查询用户绑定埋点信息")
    public List<CustomEventResp> queryCustomEvent(QueryCustomEventReq query){
        return service.queryCustomEvent(query);
    }

    @ApiRequest(value = "/front/customEventExport", note = "前端自定义事件发生次数导出")
    public FullHttpResponse customEventExport(CustomEventExportReq query) throws UnsupportedEncodingException {
        return service.customEventExport(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/front/customEventComplex", note = "前端自定义事件数据查询")
    public List<CustomEventComplexResp> customEventComplex(CustomEventComplexReq req) {
        return service.customEventComplex(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/front/customEventComplex/export", note = "前端自定义事件数据导出")
    public FullHttpResponse customEventComplexExport(CustomEventComplexReq req) throws UnsupportedEncodingException {
        return service.customEventComplexExport(UserContext.get().getProjectKey(), req);
    }

    /**
     * 后端接口耗时百分位占比
     * @return
     */
    @ApiRequest(value = "/back/apiElpTime/percentile", note = "后端接口耗时百分比")
    public Map<String, String> apiElpTimePercentile(ApiPercentileReq req) {
        return service.apiElpTimePercentile(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/back/apiElpTimeTop", note = "后端Api调用耗时Top统计")
    public Map<String, Long> apiElpTimeTop(BackTopQuery query) {
        return service.apiElpTimeTop(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/back/errorMsgTop", note = "后端接口异常Top统计")
    public Map<String, Long> errorMsgTop(BackTopQuery query) {
        return service.errorMsgTop(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/back/apiAnalysis", note = "后端接口性能分析")
    public Map<String, String> apiAnalysis(ApiOverviewReq query) {
        return service.apiAnalysis(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/back/apiAnalysisRange", note = "后端接口性能分析（时间范围）")
    public Map<String, String> apiAnalysisRange(ApiAnalysisRangeReq req) {
        return service.apiAnalysisRange(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/back/apiElpTimeTopRange", note = "后端Api调用耗时Top统计（时间范围）")
    public List<ApiElpTimeTopRangeResp> apiElpTimeTopRange(ApiElpTimeTopRangeReq req) {
        return service.apiElpTimeTopRange(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/back/apiElpTime/percentileRange", note = "后端接口耗时百分位（时间范围）")
    public List<ApiPercentileDailyResp> apiElpTimePercentileRange(ApiPercentileRangeReq req) {
        return service.apiElpTimePercentileRange(UserContext.get().getProjectKey(), req);
    }

    @ApiRequest(value = "/back/apiExp/proportion", note = "后端接口异常占比")
    public Map<String, String> apiExpProportion(ApiOverviewReq query) {
        return service.apiExpProportion(UserContext.get().getProjectKey(), query);
    }

    @ApiRequest(value = "/back/apiExp/timeGroup", note = "后端接口异常时间分布")
    public Map<String, String> apiExpTimeGroup(ApiOverviewReq query) {
        return service.apiExpTimeGroup(UserContext.get().getProjectKey(), query);
    }
}
