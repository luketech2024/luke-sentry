package com.luke.sentry.server.service.common;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.http.HttpUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.storage.config.SentryProperties;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.entity.resp.ApiTraceDetail;
import com.luke.sentry.storage.handle.QueryHandler;
import com.luke.sentry.storage.handle.query.QueryCondition;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class ApiTraceService {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private SentryProperties sentryProperties;

    private String skwParams = "{\"query\":\"query queryTrace($traceId: ID!) {\\n  trace: queryTrace(traceId: $traceId) {\\n    spans {\\n      traceId\\n      segmentId\\n      spanId\\n      parentSpanId\\n      refs {\\n        traceId\\n        parentSegmentId\\n        parentSpanId\\n        type\\n      }\\n      serviceCode\\n      startTime\\n      endTime\\n      endpointName\\n      type\\n      peer\\n      component\\n      isError\\n      layer\\n      tags {\\n        key\\n        value\\n      }\\n      logs {\\n        time\\n        data {\\n          key\\n          value\\n        }\\n      }\\n    }\\n  }\\n  }\",\"variables\":{\"traceId\":\"%s\"}}\n";

    static private String skw10Params = "{\"query\":\"query queryTrace($traceId: ID!) {\\n  trace: queryTrace(traceId: $traceId) {\\n    spans {\\n      traceId\\n      segmentId\\n      spanId\\n      parentSpanId\\n      refs {\\n        traceId\\n        parentSegmentId\\n        parentSpanId\\n        type\\n      }\\n      serviceCode\\n      serviceInstanceName\\n      startTime\\n      endTime\\n      endpointName\\n      type\\n      peer\\n      component\\n      isError\\n      layer\\n      tags {\\n        key\\n        value\\n      }\\n      logs {\\n        time\\n        data {\\n          key\\n          value\\n        }\\n      }\\n      attachedEvents {\\n        startTime {\\n          seconds\\n          nanos\\n        }\\n        event\\n        endTime {\\n          seconds\\n          nanos\\n        }\\n        tags {\\n          key\\n          value\\n        }\\n        summary {\\n          key\\n          value\\n        }\\n      }\\n    }\\n  }\\n  }\",\"variables\":{\"traceId\":\"%s\"}}";

    public PageResult<ApiTraceDetail> page(String projectKey, ApiReqQry qry) {
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, qry.getAppName());
        InfluxTemplate.Builder builder = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.api_prefix.concat(qry.getApiName());
        if ("0".equals(qry.getRuleId())) {
            qry.setSuccessed("false");
        }
        QueryCondition queryCondition = QueryHandler.buildCondition(qry);
        return builder.page(tabStr, queryCondition, qry.getPage(), qry.getPageSize(), ApiTraceDetail.class);
    }


    public ApiTraceDetail trace(String projectKey, ApiTraceQry qry) {
        ApiTraceDetail resp = new ApiTraceDetail();
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(qry.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryTime = new QueryCondition("time", SqlCondition.ge, qry.getDate());
        queryTime.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"));
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, qry.getAppName());
        InfluxTemplate.Builder builder = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.api_prefix.concat(qry.getApiName());
        QueryCondition queryCondition = QueryHandler.buildCondition(qry);
        queryCondition.and(queryTime);
        List<ApiTraceDetail> details = builder.query(tabStr, queryCondition, ApiTraceDetail.class);
        if (details != null && !details.isEmpty()) {
            resp = details.get(0);
        }
        return resp;
    }

    /**
     * SkyWalking 8.x / 9.x 链路查询
     */
    public String swkDetail(String projectKey, SwkDetailQry qry) {
        String data;
        String skwUrl = skywalkingUrl(projectKey);
        try {
            data = HttpUtil.post(skwUrl, String.format(skwParams, qry.getTraceID()), 120000);
        } catch (Exception e) {
            log.error("获取skywalking数据异常，原因:", e);
            throw RespCodeEnum.DATA_LOAD_ERROR.instanceException();
        }
        return data;
    }

    /**
     * SkyWalking 10.x 链路查询（查询语句包含 attachedEvents 等 10.x 字段）
     */
    public String swk10Detail(String projectKey, SwkDetailQry qry) {
        String data;
        String skwUrl = skywalkingUrl(projectKey);
        String skwParams = skw10Params;
        try {
            data = HttpUtil.post(skwUrl, String.format(skwParams, qry.getTraceID()), 120000);
        } catch (Exception e) {
            log.error("获取skywalking10数据异常，原因:", e);
            throw RespCodeEnum.DATA_LOAD_ERROR.instanceException();
        }
        return data;
    }

    private String skywalkingUrl(String projectKey) {
        SentryProperties.Skywalking cfg = sentryProperties.skywalkingOf(projectKey);
        if (!cfg.isEnabled() || StringUtils.isBlank(cfg.getUrl())) {
            throw new SentryException("SkyWalking 未启用，请配置 luke-sentry.skywalking.enabled 和 url");
        }
        return cfg.getUrl();
    }
}
