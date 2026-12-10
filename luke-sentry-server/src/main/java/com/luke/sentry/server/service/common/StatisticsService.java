package com.luke.sentry.server.service.common;

import cn.hutool.core.collection.CollectionUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateTime;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.http.ContentType;
import com.alibaba.excel.EasyExcel;
import com.alibaba.excel.ExcelWriter;
import com.alibaba.excel.write.metadata.WriteSheet;
import com.alibaba.excel.write.style.column.LongestMatchColumnWidthStyleStrategy;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.*;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.server.entity.front.FrontIndexItem;
import com.luke.sentry.server.entity.request.*;
import com.luke.sentry.server.entity.resp.*;
import com.luke.sentry.server.util.AsyncExecutor;
import com.luke.sentry.storage.entity.CustomEvent;
import com.luke.sentry.storage.entity.ExcepRule;
import com.luke.sentry.storage.handle.LocalDateTimeHandler;
import com.luke.sentry.storage.handle.QueryHandler;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import java.io.ByteArrayOutputStream;
import java.io.UnsupportedEncodingException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.net.URLEncoder;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.http.*;
import lombok.extern.slf4j.Slf4j;
import org.influxdb.dto.QueryResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Component;

import static com.luke.sentry.server.netty.head.HttpHeadParameter.UTF_8;


@Component
@Slf4j
public class StatisticsService {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private AppListService appListService;

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private ExcepRuleService ruleService;

    @Autowired
    private CustomEventService customEventService;

    public List<ApiMonitorToday> today(String projectKey, String appName) {
        List<ApiMonitorToday> apiMonitorTodayList = Collections.synchronizedList(new ArrayList<>());
        String dbname = endPointService.getDatabaseName(EndPointEnum.BACK, appName);
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        Map<String, String> apiMap = appListService.getApiList(projectKey, appName);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(new Date(), "yyyy-MM-dd"));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.tomorrow(), "yyyy-MM-dd"));
        QueryFunc countFunc = new CountFunc("apiNote", "count");
        QueryFunc menFunc  = new MeanFunc("elpasedTime", "meanElpTime");
        apiMap.entrySet().forEach(f -> {
            ApiMonitorToday today = new ApiMonitorToday();
            try {
                CompletableFuture<Long> succCountFuture = CompletableFuture.supplyAsync(() -> {
                    QueryCondition succQry = new QueryCondition("successed", SqlCondition.eq, "true");
                    succQry.and(queryCondition);
                    List<Map<String, Object>> succResult = influxTemplate.influxBuild(dbname).func(Constants.api_prefix.concat(f.getKey()), succQry, countFunc);
                    return succResult;
                }, AsyncExecutor.executor).thenApply(succResult -> {
                    long succCount = 0L;
                    if (succResult != null && !succResult.isEmpty()) {
                        succCount = new BigDecimal(String.valueOf(succResult.get(0).getOrDefault("count", 0))).longValue();
                    }
                    return succCount;
                });

                QueryCondition failQry = new QueryCondition("successed", SqlCondition.eq, "false");
                failQry.and(queryCondition);
                CompletableFuture<Long> failCountFuture = CompletableFuture.supplyAsync(() -> {
                    List<Map<String, Object>> failResult = influxTemplate.influxBuild(dbname).func(Constants.api_prefix.concat(f.getKey()), failQry, countFunc);
                    return failResult;
                }, AsyncExecutor.executor).thenApply(failResult -> {
                    long failCount = 0L;
                    if (failResult != null && !failResult.isEmpty()) {
                        failCount = new BigDecimal(String.valueOf(failResult.get(0).getOrDefault("count", 0))).longValue();
                    }
                    return failCount;
                });

                CompletableFuture<Long> customExpCountFuture = CompletableFuture.supplyAsync(() -> {
                    QueryCondition customExpQry = new QueryCondition("ruleId", SqlCondition.ne, "0");
                    customExpQry.and(failQry);
                    List<Map<String, Object>> customExpResult = influxTemplate.influxBuild(dbname).func(Constants.api_prefix.concat(f.getKey()), customExpQry, countFunc);
                    return customExpResult;
                }, AsyncExecutor.executor).thenApply(customExpResult -> {
                    long customExpCount = 0L;
                    if (customExpResult != null && !customExpResult.isEmpty()) {
                        customExpCount = new BigDecimal(String.valueOf(customExpResult.get(0).getOrDefault("count", 0))).longValue();
                    }
                    return customExpCount;
                });

                CompletableFuture<Long> runtimeExpCountFuture = CompletableFuture.supplyAsync(() -> {
                    QueryCondition runtimeExpQry = new QueryCondition("ruleId", SqlCondition.eq, "0");
                    runtimeExpQry.and(failQry);
                    List<Map<String, Object>> runtimeExpResult = influxTemplate.influxBuild(dbname).func(Constants.api_prefix.concat(f.getKey()), runtimeExpQry, countFunc);
                    return runtimeExpResult;
                }, AsyncExecutor.executor).thenApply(runtimeExpResult -> {
                    long runtimeExpCount = 0L;
                    if (runtimeExpResult != null && !runtimeExpResult.isEmpty()) {
                        runtimeExpCount = new BigDecimal(String.valueOf(runtimeExpResult.get(0).getOrDefault("count", 0))).longValue();
                    }
                    return runtimeExpCount;
                });

                CompletableFuture<BigDecimal> meanElpTimeFuture = CompletableFuture.supplyAsync(() -> {
                    List<Map<String, Object>> meanResult = influxTemplate.influxBuild(dbname).func(Constants.api_prefix.concat(f.getKey()), queryCondition, menFunc);
                    return meanResult;
                }, AsyncExecutor.executor).thenApply(meanResult -> {
                    BigDecimal meanElpTime = BigDecimal.ZERO;
                    if (meanResult != null && !meanResult.isEmpty()) {
                        meanElpTime = meanElpTime.add(new BigDecimal(String.valueOf(meanResult.get(0).getOrDefault("meanElpTime", 0))));
                    }
                    return meanElpTime;
                });

                CompletableFuture<Long> altCountFuture = CompletableFuture.supplyAsync(() -> {
                    QueryFunc altCountFunc = new SumFunc("alt_count", "count");
                    List<Map<String, Object>> altResult = influxTemplate.influxBuild(dbname).func(Constants.cq_prefix.concat(f.getKey()).concat(Constants.hour), queryCondition, altCountFunc);
                    return altResult;
                }, AsyncExecutor.executor).thenApply(altResult -> {
                    long altCount = 0L;
                    if (altResult != null && !altResult.isEmpty()) {
                        altCount = new BigDecimal(String.valueOf(altResult.get(0).getOrDefault("count", 0))).longValue();
                    }
                    return altCount;
                });

                today.setAppName(appName);
                today.setApiName(f.getKey());
                today.setApiNote(f.getValue());
                today.setSuccessCount(succCountFuture.get());
                today.setExceptionCount(failCountFuture.get());
                today.setRequestCount(today.getSuccessCount() + today.getExceptionCount());
                today.setAlerterCount(altCountFuture.get());
                today.setCustomExpCount(customExpCountFuture.get());
                today.setRuntimeExpCount(runtimeExpCountFuture.get());
                if (today.getRequestCount() == 0) {
                    today.setHealthScore(100);
                    today.setExceptionRate("0%");
                } else if (today.getSuccessCount() == today.getRequestCount()) {
                    today.setHealthScore(100);
                    today.setExceptionRate("0%");
                } else if (today.getExceptionCount() == today.getRequestCount()) {
                    today.setHealthScore(0);
                    today.setExceptionRate("100%");
                } else {
                    today.setHealthScore(BigDecimal.valueOf(today.getSuccessCount()).divide(BigDecimal.valueOf(today.getRequestCount()), 2, RoundingMode.FLOOR).multiply(BigDecimal.valueOf(100)).intValue());
                    today.setExceptionRate(BigDecimal.valueOf(today.getExceptionCount()).divide(BigDecimal.valueOf(today.getRequestCount()), 2, RoundingMode.DOWN).multiply(BigDecimal.valueOf(100)).toPlainString()+"%");
                }
                today.setAvgElpasedTime(meanElpTimeFuture.get().setScale(2, RoundingMode.CEILING).toPlainString());
                apiMonitorTodayList.add(today);
            } catch (Exception e) {
                log.error("后端应用今日实时数据统计异常，应用：{}，接口：{}，原因:", appName, f.getKey(), e);
            }
        });
        return apiMonitorTodayList;
    }

    public Map<String, String> apiStatistics(String projectKey, ApiIndexQuery query) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        String dbname = endPointService.getDatabaseName(EndPointEnum.BACK, query.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDuration().getBeginDate());
        queryCondition.and("time", SqlCondition.lt, query.getDuration().getEndDate());
        queryCondition.group("time("+query.getDuration().getNum()+query.getDuration().getUnit().getUnit()+") fill(0) ");
        List<Map<String, Object>> queryResult;
        if (query.getDuration().getUnit() == IndexDateUnit.MINUTE) {
            queryResult = query.getIndexItem().realTimeQuery(influxBuild, query.getApiName(), queryCondition);
        } else {
            queryResult = query.getIndexItem().oldDataQuery(influxBuild, query.getApiName(), queryCondition);
        }
        if (queryResult != null) {
            for (int i = 0; i < queryResult.size(); i++) {
                Map<String, Object> funcVal = queryResult.get(i);
                String key = String.valueOf(funcVal.getOrDefault("time", "")).replace("T", " ");
                if (key.contains("+")) {
                    key = key.substring(0, key.indexOf("+"));
                }
                resultMap.put(key, new BigDecimal(String.valueOf(funcVal.getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        }
        return resultMap;
    }

    /**
     * 获取默认值
     * @param future
     * @param timeout
     * @param unit
     * @param defVal
     * @return
     * @param <T>
     */
    public <T> T getFutureDefault(String name, CompletableFuture<T> future, long timeout, TimeUnit unit, T defVal) {
        try {
            return future.get(timeout, unit);
        } catch (Exception e) {
            log.warn("异步任务:{} 处理超时， 超时时间：{},{}", name, timeout, unit.name());
            try {
                // 超时了，将任务取消掉，线程释放
                future.cancel(true);
            } catch (Exception ex) {}
            return defVal;
        }
    }

    public FrontMonitorToday frontToday(String projectKey, String appName) {
        FrontMonitorToday frontMonitorToday = new FrontMonitorToday();
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, appName);
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(new Date(), "yyyy-MM-dd"));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.tomorrow(), "yyyy-MM-dd"));
        try {
            String pvTabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());

            // 统计今天PV
            CompletableFuture<Long> curPvFuture = CompletableFuture.supplyAsync(() -> {
                QueryCondition pvQryCondition = new QueryCondition("type", SqlCondition.eq, "PV");
                pvQryCondition.and(queryCondition);
                CountFunc countKey = new CountFunc("customerKey", "count");
                List<Map<String, Object>> pvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, pvQryCondition, countKey);
                return pvResult;
            }, AsyncExecutor.executor).thenApply(pvResult -> {
                long curPv = 0L;
                if (pvResult != null && !pvResult.isEmpty()) {
                    curPv = new BigDecimal(String.valueOf(pvResult.get(0).getOrDefault("count", 0))).longValue();
                }
                return curPv;
            });

            // 统计今天UV
            CountFunc distanceCountKey = new CountFunc(null, "count");
            distanceCountKey.setNestedFunc(new DistinctFunc("customerKey"));
            CompletableFuture<Long> totalUvFuture = CompletableFuture.supplyAsync(() -> {
                QueryCondition uvQryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
                uvQryCondition.and(queryCondition);
                List<Map<String, Object>> uvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, uvQryCondition, distanceCountKey);
                return uvResult;
            }, AsyncExecutor.executor).thenApply(uvResult -> {
                long totalUv = 0L;
                if (uvResult != null && !uvResult.isEmpty()) {
                    totalUv = new BigDecimal(String.valueOf(uvResult.get(0).getOrDefault("count", 0))).longValue();
                }
                return totalUv;
            });


            // 老用户UV
            CompletableFuture<Long> oldUvFuture = CompletableFuture.supplyAsync(() -> {
                QueryCondition uvQryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
                uvQryCondition.and("newStatus", SqlCondition.eq, "o_uv").and(queryCondition);
                List<Map<String, Object>> oldUvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, uvQryCondition, distanceCountKey);
                return oldUvResult;
            }, AsyncExecutor.executor).thenApply(oldUvResult -> {
                long oldUv = 0L;
                if (oldUvResult != null && !oldUvResult.isEmpty()) {
                    oldUv = new BigDecimal(String.valueOf(oldUvResult.get(0).getOrDefault("count", 0))).longValue();
                }
                return oldUv;
            });


            // 新用户UV
            CompletableFuture<Long> newUvFuture = CompletableFuture.supplyAsync(() -> {
                QueryCondition uvQryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
                uvQryCondition.and("newStatus", SqlCondition.eq, "n_uv").and(queryCondition);
                List<Map<String, Object>> newUvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, uvQryCondition, distanceCountKey);
                return newUvResult;
            }, AsyncExecutor.executor).thenApply(newUvResult -> {
                long newUv = 0L;
                if (newUvResult != null && !newUvResult.isEmpty()) {
                    newUv = new BigDecimal(String.valueOf(newUvResult.get(0).getOrDefault("count", 0))).longValue();
                }
                return newUv;
            });

            frontMonitorToday.setCurPv(getFutureDefault("统计今日PV任务", curPvFuture, 10, TimeUnit.SECONDS, 0L));
            frontMonitorToday.setTotalUv(getFutureDefault("统计今日UV任务", totalUvFuture, 10, TimeUnit.SECONDS, 0L));
            frontMonitorToday.setOldUv(getFutureDefault("统计今日老用户数量任务", oldUvFuture, 5, TimeUnit.SECONDS, 0L));
            frontMonitorToday.setNewUv(getFutureDefault("统计今日新用户任务", newUvFuture, 5, TimeUnit.SECONDS, 0L));

            if (frontMonitorToday.getCurPv() > 0) {

                // js报错率
                String jsErrorTabStr = Constants.front_prefix.concat(FrontAgentType.JS_ERROR.name().toLowerCase());
                CompletableFuture<Double> jsErrorRateFuture = CompletableFuture.supplyAsync(() -> {
                    List<Map<String, Object>> disCountResult = influxTemplate.influxBuild(dbname).func(jsErrorTabStr, queryCondition, distanceCountKey);
                    return disCountResult;
                }, AsyncExecutor.executor).thenApply(disCountResult -> {
                    double jsErrorRate = 0;
                    if (disCountResult != null && !disCountResult.isEmpty()) {
                        jsErrorRate = new BigDecimal(String.valueOf(disCountResult.get(0).getOrDefault("count", 0)))
                                .divide(BigDecimal.valueOf(frontMonitorToday.getTotalUv()),2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue();
                    }
                    return jsErrorRate;
                });


                // 静态资源报错率
                String loadRsTabStr = Constants.front_prefix.concat(FrontAgentType.LOADER_RESOURCE.name().toLowerCase());
                CompletableFuture<Double> resourceErrorRateFuture = CompletableFuture.supplyAsync(() -> {
                    List<Map<String, Object>> loadRsResult = influxTemplate.influxBuild(dbname).func(loadRsTabStr, queryCondition, distanceCountKey);
                    return loadRsResult;
                }, AsyncExecutor.executor).thenApply(loadRsResult -> {
                    double resourceErrorRate = 0;
                    if (loadRsResult != null && !loadRsResult.isEmpty()) {
                        resourceErrorRate = new BigDecimal(String.valueOf(loadRsResult.get(0).getOrDefault("count", 0)))
                                .divide(BigDecimal.valueOf(frontMonitorToday.getTotalUv()),2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue();
                    }
                    return resourceErrorRate;
                });

                frontMonitorToday.setJsErrorRate(getFutureDefault("统计今日JS错误率任务", jsErrorRateFuture, 5, TimeUnit.SECONDS, 0.0));
                frontMonitorToday.setResourceErrorRate(getFutureDefault("统计今日静态资源错误率任务", resourceErrorRateFuture, 5, TimeUnit.SECONDS, 0.0));
            } else {
                frontMonitorToday.setJsErrorRate(0);
                frontMonitorToday.setResourceErrorRate(0);
            }

            // API 接口调用报错率
            String apiIvkTabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
            List<Map<String, Object>> apiIvkErrorCountResult = influxTemplate.influxBuild(dbname).func(apiIvkTabStr, queryCondition, distanceCountKey);
            long apiIvkCount = 0L;
            if (apiIvkErrorCountResult != null && !apiIvkErrorCountResult.isEmpty()) {
                apiIvkCount = new BigDecimal(String.valueOf(apiIvkErrorCountResult.get(0).getOrDefault("count", 0))).longValue();
            }
            if (apiIvkCount == 0) {
                frontMonitorToday.setApiErrorRate(0);
            } else {
                QueryCondition errorQry = new QueryCondition("statusText", SqlCondition.ne, "OK");
                errorQry.and(queryCondition);
                List<Map<String, Object>> errorResult = influxTemplate.influxBuild(dbname).func(apiIvkTabStr, errorQry, distanceCountKey);
                if (errorResult != null && !errorResult.isEmpty()) {
                    frontMonitorToday.setApiErrorRate(new BigDecimal(String.valueOf(errorResult.get(0).getOrDefault("count", 0)))
                            .divide(BigDecimal.valueOf(apiIvkCount), 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue());
                }
            }
            frontMonitorToday.setCustomErrorRate(0);
            // 健康分计算：js错误率 * 50% + 接口错误 * 20% + 静态资源错误率 * 30%
            BigDecimal jsErrorScore = BigDecimal.valueOf(frontMonitorToday.getJsErrorRate()).multiply(BigDecimal.valueOf(0.5));
            BigDecimal apiErrorScore = BigDecimal.valueOf(frontMonitorToday.getApiErrorRate()).multiply(BigDecimal.valueOf(0.2));
            BigDecimal rsErrorScore = BigDecimal.valueOf(frontMonitorToday.getResourceErrorRate()).multiply(BigDecimal.valueOf(0.3));
            int healthScore = 100 - (jsErrorScore.add(apiErrorScore).add(rsErrorScore).setScale(2, RoundingMode.CEILING).intValue());
            frontMonitorToday.setHealthScore(healthScore);
        } catch (Exception e) {
            log.error("前端应用今日实时数据统计异常，应用：{}，原因：", appName, e);
        }
        return frontMonitorToday;
    }

    public Map<String, String> apiOverview(String projectKey, ApiOverviewReq req) {
        Map<String, String> result = new ConcurrentHashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1d) fill(0) ");
        Arrays.asList(ApiIndexItem.REQ_COUNT, ApiIndexItem.ALT_COUNT, ApiIndexItem.FAIL_COUNT, ApiIndexItem.SUCC_COUNT, ApiIndexItem.ELPTIME_MEAN).parallelStream().forEach(item -> {
            result.put(item.name().toLowerCase(), "0");
            List<Map<String, Object>> queryResult;
            if (req.getDate().equals(DateUtil.today())) {
                queryResult = item.realTimeQuery(influxBuild, req.getApiName(), queryCondition);
            } else {
                queryResult = item.oldDataQuery(influxBuild, req.getApiName(), queryCondition);
            }
            if (queryResult != null && !queryResult.isEmpty()) {
                result.put(item.name().toLowerCase(), new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        });
        return result;
    }

    public List<FrontOverview> frontOverview(String projectKey, FrontOverviewReq req) {
        List<FrontOverview> result = Collections.synchronizedList(new ArrayList<>());
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        DateTime yesterday = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), -1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1d) fill(0) ");
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        Arrays.asList(FrontIndexItem.PV_COUNT, FrontIndexItem.UV_COUNT, FrontIndexItem.NUV_COUNT, FrontIndexItem.IP_COUNT, FrontIndexItem.FREQUENCY_COUNT).parallelStream().forEach(item -> {
            FrontOverview frontOverview = new FrontOverview();
            frontOverview.setIndexItem(item.name());
            frontOverview.setNumVal("0");
            frontOverview.setCompYesterdayTrend("0%");
            frontOverview.setSymbol("UP");
            List<Map<String, Object>> queryResult;
            if (req.getDate().equals(DateUtil.today())) {
                queryResult = item.realTimeQuery(influxBuild, queryCondition);
            } else {
                queryResult = item.oldDataQuery(influxBuild, queryCondition);
            }
            BigDecimal oldNumVal = BigDecimal.ZERO;
            QueryCondition yesterdayCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(yesterday, DatePattern.NORM_DATE_PATTERN));
            yesterdayCondition.and("time", SqlCondition.lt,  req.getDate());
            yesterdayCondition.group("time(1d) fill(0) ");
            List<Map<String, Object>> oldDataQuery = item.oldDataQuery(influxBuild, yesterdayCondition);
            if (oldDataQuery != null && !oldDataQuery.isEmpty()) {
                oldNumVal = new BigDecimal(String.valueOf(oldDataQuery.get(0).getOrDefault("count", "0")));
            }
            if (queryResult != null && !queryResult.isEmpty()) {
                BigDecimal numVal = new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("count", "0")));
                frontOverview.setNumVal(numVal.setScale(2, RoundingMode.CEILING).toPlainString());
                if (oldNumVal.compareTo(BigDecimal.ZERO) == 0) {
                    String compYesterdayTrend = numVal.multiply(BigDecimal.valueOf(100)).setScale(2, RoundingMode.CEILING).toPlainString();
                    frontOverview.setSymbol("UP");
                    frontOverview.setCompYesterdayTrend(compYesterdayTrend + "%");
                } else {
                    BigDecimal subtractVal = numVal.subtract(oldNumVal);
                    if (subtractVal.compareTo(BigDecimal.ZERO) > 0) {
                        String compYesterdayTrend = subtractVal.divide(oldNumVal, 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        frontOverview.setSymbol("UP");
                        frontOverview.setCompYesterdayTrend(compYesterdayTrend + "%");
                    } else if (subtractVal.compareTo(BigDecimal.ZERO) < 0) {
                        frontOverview.setSymbol("DOWN");
                        String compYesterdayTrend = subtractVal.divide(oldNumVal, 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).abs().toPlainString();
                        frontOverview.setCompYesterdayTrend(compYesterdayTrend + "%");
                    }
                }
            }
            result.add(frontOverview);
        });
        return result;
    }

    public Map<String, String> frontStatistics(String projectKey, FrontIndexQuery query) {
        Map<String, String> resultMap = new LinkedHashMap<>();
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDuration().getBeginDate());
        queryCondition.and("time", SqlCondition.lt, query.getDuration().getEndDate());
        queryCondition.group("time("+query.getDuration().getNum()+query.getDuration().getUnit().getUnit()+") fill(0) ");
        List<Map<String, Object>> queryResult;
        if (query.getDuration().getUnit() == IndexDateUnit.MINUTE || query.isRealTime()) {
            queryResult = query.getIndexItem().realTimeQuery(influxBuild, queryCondition);
        } else {
            queryResult = query.getIndexItem().oldDataQuery(influxBuild, queryCondition);
        }
        if (queryResult != null) {
            for (int i = 0; i < queryResult.size(); i++) {
                Map<String, Object> funcVal = queryResult.get(i);
                String key = String.valueOf(funcVal.getOrDefault("time", "")).replace("T", " ");
                if (key.contains("+")) {
                    key = key.substring(0, key.indexOf("+"));
                }
                resultMap.put(key, new BigDecimal(String.valueOf(funcVal.getOrDefault("count", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        }
        return resultMap;
    }

    public List<TopEntity> frontTopQuery(String projectKey, FrontTopQuery query) {
        List<TopEntity> result;
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(query.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1d)");
        if (query.getDate().equals(DateUtil.today())) {
            result = query.getItem().realTimeQuery(influxBuild, queryCondition, query.getTopNum());
        } else {
            result = query.getItem().oldDataQuery(influxBuild, queryCondition, query.getTopNum());
        }
        return result;
    }

//    public Map<String, Integer> userCityStatistics(String projectKey, UserCityQuery query) {
//        Map<String, Integer> result = new HashMap<>();
//        String uvTabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
//        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
//        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
//        CountFunc countKey = new CountFunc("customerKey", "count");
//        QueryCondition uvQryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
//        uvQryCondition.and("time", SqlCondition.ge, query.getDate())
//                .and("time", SqlCondition.lt, DateUtil.offsetDay(DateUtil.parse(query.getDate(), "yyyy-MM-dd"), 1));
//        uvQryCondition.group("address");
//        QueryResult queryResult = influxTemplate.influxBuild(dbname).group(uvTabStr, uvQryCondition, countKey);
//        List<QueryResult.Result> resultList =  queryResult.getResults();
//        //把查询出的结果集转换成对应的实体对象，聚合成list
//        for(QueryResult.Result results : resultList){
//            List<QueryResult.Series> seriesList = results.getSeries();
//            if(seriesList != null && seriesList.size() != 0) {
//                for(QueryResult.Series series : seriesList){
//                    // 截取，只保留省份
//                    String address = series.getTags().get("address").split("-")[0].replace("省", "");
//                    List<List<Object>> values = series.getValues();
//                    if(values != null && values.size() != 0) {
//                        Integer count = new BigDecimal(String.valueOf(values.get(0).get(1))).intValue();
//                        Integer oldCount = result.getOrDefault(address, 0);
//                        result.put(address, oldCount + count);
//                    }
//                }
//            }
//        }
//        return result;
//    }


    public List<JsErrorResp> highJsErrorQuery(String projectKey, HighJsErrorReq query) {
        List<JsErrorResp> result = new ArrayList<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        QueryCondition condition = QueryHandler.buildCondition(query);
        condition.group("message,os,infoType");
        CountFunc countFunc = new CountFunc("null", "uv_count");
        countFunc.setNestedFunc(new DistinctFunc("customerKey"));
        // count(distinct(customerKey)) as uv_count, count(customerKey) as os_count
        CountFunc osFunc = new CountFunc("customerKey", "os_count");
        QueryResult queryResult = influxTemplate.influxBuild(dbName).groupWithTagsFlag(Constants.front_prefix + FrontAgentType.JS_ERROR.name().toLowerCase(), condition, countFunc, osFunc);
        List<QueryResult.Result> resultList =  queryResult.getResults();
        Map<String, JsErrorResp> mapResult = new HashMap<>();
        //把查询出的结果集转换成对应的实体对象，聚合成list
        for(QueryResult.Result results : resultList){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    // tag message
                    String message = series.getTags().get("message");
                    // tag os
                    String os = series.getTags().get("os");
                    // tag infoType
                    String infoType = series.getTags().get("infoType");
                    // 由于查询count(distinct("customerKey") as "uv_count",count("customerKey") as "os_count"使用聚合函数，故实际values只有一列有效数据
                    List<List<Object>> values = series.getValues();
                    JsErrorResp jsErrorResp = new JsErrorResp();
                    if (mapResult.containsKey(message)) {
                        jsErrorResp = mapResult.get(message);
                        if(values != null && values.size() != 0) {
                            // 在同一数据库下，仅当rp，tab以及tags即message、os、infoType完全相同时属于同一series
                            // 先按照message分组。当message相同时再按照os分组，最后若os相同则按照infoType分组
                            Map<String, Long> osTop = jsErrorResp.getOsTop();
                            osTop.put(os, osTop.getOrDefault(os, 0L) + new BigDecimal(String.valueOf(values.get(0).get(2))).longValue());
                            jsErrorResp.setPeopleNum(jsErrorResp.getPeopleNum() + new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                        }
                    } else {
                        jsErrorResp.setMessage(message);
                        jsErrorResp.setInfoType(infoType);
                        if(values != null && values.size() != 0) {
                            // String.valueOf(values.get(0).get(2)) -> os_count字段值
                            jsErrorResp.getOsTop().put(os, new BigDecimal(String.valueOf(values.get(0).get(2))).longValue());
                            // String.valueOf(values.get(0).get(1)) -> uv_count字段值
                            jsErrorResp.setPeopleNum(new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                        }
                    }
                    mapResult.put(message, jsErrorResp);
                }
            }
        }
        result.addAll(mapResult.values());
        for (JsErrorResp resp : result) {
            resp.setHappenNum(resp.getOsTop().values().stream().reduce((a, b) -> a+b).get());
        }
        if (result.size() > 1) {
            if (query.getOrderBy() == 1) {
                result.sort((a, b) -> Long.compare(b.getPeopleNum(), a.getPeopleNum()));
            } else {
                result.sort((a, b) -> Long.compare(b.getHappenNum(), a.getHappenNum()));
            }
        }
        return result;
    }

    public List<ApiInvokerErrorResp> apiInvokerErrorTop(String projectKey, FrontTopQuery query) {
        List<ApiInvokerErrorResp> result = new ArrayList<>();
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(query.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN))
        .and("statusText", SqlCondition.ne, "OK");
        queryCondition.group("httpUrl");
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
        CountFunc countKey = new CountFunc("customerKey", "count");
        CountFunc userCountKey = new CountFunc("null", "uv_count");
        QueryFunc distinctKey = new DistinctFunc("customerKey");
        userCountKey.setNestedFunc(distinctKey);
        QueryResult queryResult = influxBuild.group(tabStr, queryCondition, countKey, userCountKey);
        //把查询出的结果集转换成对应的实体对象，聚合成list
        ApiInvokerErrorResp errorResp;
        for(QueryResult.Result results : queryResult.getResults()){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    errorResp = new ApiInvokerErrorResp();
                    errorResp.setHttpUrl(series.getTags().get("httpUrl"));
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        errorResp.setErrorNum(new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                        errorResp.setPeopleNum(new BigDecimal(String.valueOf(values.get(0).get(2))).longValue());
                    }
                    result.add(errorResp);
                }
            }
        }
        result.sort((a, b) -> Long.compare(b.getErrorNum(), a.getErrorNum()));
        if (result.size() > query.getTopNum()) {
            result = result.subList(0, query.getTopNum());
        }
        return result;
    }

    public List<Long> timeConsumingQuery(String projectKey, TimeConsumingReq req, FrontAgentType agentType, String keyWord) {
        List<Long> result = new ArrayList<>();
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        String tabStr = Constants.front_prefix.concat(agentType.name().toLowerCase());
        CountFunc countKey = new CountFunc("customerKey", "count");
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        QueryCondition condition = queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        for (int i = 0; i < req.getTimeSegments().size(); i++) {
            QueryCondition chaildCdt = null;
            TimeSegment segment = req.getTimeSegments().get(i);
            if (segment.getLeft() != null ) {
                chaildCdt = new QueryCondition(keyWord, SqlCondition.ge, segment.getLeft());
            }
            if (segment.getRight() != null) {
                if (chaildCdt == null) {
                    chaildCdt = new QueryCondition(keyWord, SqlCondition.lt, segment.getRight());
                } else {
                    chaildCdt.and(keyWord, SqlCondition.lt, segment.getRight());
                }
            }
            condition.and(chaildCdt);
            List<Map<String, Object>> queryResult = influxBuild.func(tabStr, queryCondition, countKey);
            long count = 0;
            if (queryResult != null && !queryResult.isEmpty()) {
                count = new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("count", 0))).longValue();
            }
            result.add(i, count);
        }
        return result;
    }

    public List<ResourceErrorResp> resourceErrorTop(String projectKey, FrontTopQuery query) {
        List<ResourceErrorResp> result = new ArrayList<>();
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(query.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("sourceUrl");
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        String tabStr = Constants.front_prefix.concat(FrontAgentType.LOADER_RESOURCE.name().toLowerCase());
        CountFunc countKey = new CountFunc("customerKey", "count");
        CountFunc userCountKey = new CountFunc("null", "uv_count");
        QueryFunc distinctKey = new DistinctFunc("customerKey");
        userCountKey.setNestedFunc(distinctKey);
        CountFunc pageCountKey = new CountFunc("null", "page_count");
        pageCountKey.setNestedFunc(new DistinctFunc("compeleteUrl"));
        QueryResult queryResult = influxBuild.group(tabStr, queryCondition, countKey, userCountKey, pageCountKey);
        //把查询出的结果集转换成对应的实体对象，聚合成list
        ResourceErrorResp errorResp;
        for(QueryResult.Result results : queryResult.getResults()){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    errorResp = new ResourceErrorResp();
                    errorResp.setSourceUrl(series.getTags().get("sourceUrl"));
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        errorResp.setErrorNum(new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                        errorResp.setPeopleNum(new BigDecimal(String.valueOf(values.get(0).get(2))).longValue());
                        errorResp.setPageNum(new BigDecimal(String.valueOf(values.get(0).get(3))).longValue());
                    }
                    result.add(errorResp);
                }
            }
        }
        result.sort((a, b) -> Long.compare(b.getErrorNum(), a.getErrorNum()));
        if (result.size() > query.getTopNum()) {
            result = result.subList(0, query.getTopNum());
        }
        return result;
    }

    public List<ApiInvokerAnalysisResp> apiInvokerAnalysis(String projectKey, FrontBaseQuery query) {
        List<ApiInvokerAnalysisResp> resp = new ArrayList<>();
        String tabStr = Constants.front_prefix + FrontAgentType.API_INVOKE.name().toLowerCase();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        QueryCondition condition = QueryHandler.buildCondition(query);
        condition.group("httpUrl");
        CountFunc countFunc = new CountFunc("customerKey", "count");
        CountFunc uvCountFunc = new CountFunc("null", "uv_count");
        uvCountFunc.setNestedFunc(new DistinctFunc("customerKey"));
        QueryFunc meanFunc = new MeanFunc("loadTime", "mean_load");
        QueryResult queryResult = influxTemplate.influxBuild(dbName).group(tabStr, condition, countFunc, uvCountFunc, meanFunc);
        //把查询出的结果集转换成对应的实体对象，聚合成list
        ApiInvokerAnalysisResp apiInvokerAnalysisResp;
        for(QueryResult.Result results : queryResult.getResults()) {
            List<QueryResult.Series> seriesList = results.getSeries();
            if (seriesList != null && seriesList.size() != 0) {
                for (QueryResult.Series series : seriesList) {
                    String httpUrl = series.getTags().get("httpUrl");
                    apiInvokerAnalysisResp = new ApiInvokerAnalysisResp();
                    apiInvokerAnalysisResp.setHttpUrl(httpUrl);
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        apiInvokerAnalysisResp.setInvokeNum(new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                        apiInvokerAnalysisResp.setPeopleNum(new BigDecimal(String.valueOf(values.get(0).get(2))).longValue());
                        apiInvokerAnalysisResp.setMeanLoad(new BigDecimal(String.valueOf(values.get(0).get(3))).setScale(2, RoundingMode.CEILING).doubleValue());
                    }
                    if (apiInvokerAnalysisResp.getInvokeNum() > 0) {
                        QueryCondition cdt = new QueryCondition("httpUrl", SqlCondition.eq, httpUrl);
                        condition.setGroupKey(null);
                        cdt.and(condition);
                        cdt.group("compeleteUrl");
                        QueryResult pageResult = influxTemplate.influxBuild(dbName).group(tabStr, cdt, countFunc);
                        Map<String, Long> pageCountMap = apiInvokerAnalysisResp.getPageCount();
                        pageResult.getResults().get(0).getSeries().forEach(f -> {
                            String compeleteUrl = f.getTags().get("compeleteUrl");
                            if(f.getValues() != null && f.getValues().size() != 0) {
                                long pageNum = new BigDecimal(String.valueOf(f.getValues().get(0).get(1))).longValue();
                                pageCountMap.put(compeleteUrl, pageNum);
                            }
                        });
                    }
                    apiInvokerAnalysisResp.setHappenPageNum(apiInvokerAnalysisResp.getPageCount().size());
                    resp.add(apiInvokerAnalysisResp);
                }
            }
        }
        if (resp.size() > 1) {
            resp.sort((a, b) -> Long.compare(b.getInvokeNum(), a.getInvokeNum()));
        }
        return resp;
    }

    public HealthMonitoringResp healthMonitoring(String projectKey, FrontOverviewReq query) {
        HealthMonitoringResp resp = new HealthMonitoringResp();
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(query.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"));
        // 统计PV
        String pvTabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
        QueryCondition pvQryCondition = new QueryCondition("type", SqlCondition.eq, "PV");
        pvQryCondition.and(queryCondition);
        CountFunc countKey = new CountFunc("customerKey", "count");
        CountFunc distanceCountKey = new CountFunc(null, "count");
        distanceCountKey.setNestedFunc(new DistinctFunc("customerKey"));
        List<Map<String, Object>> pvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, pvQryCondition, countKey);
        long curPv = 0L;
        if (pvResult != null && !pvResult.isEmpty()) {
            curPv = new BigDecimal(String.valueOf(pvResult.get(0).getOrDefault("count", 0))).longValue();
        }
        if (curPv > 0) {
            // 统计UV
            long totalUv = 0L;
            QueryCondition uvQryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
            uvQryCondition.and(queryCondition);
            List<Map<String, Object>> uvResult = influxTemplate.influxBuild(dbname).func(pvTabStr, uvQryCondition, distanceCountKey);
            if (uvResult != null && !uvResult.isEmpty()) {
                totalUv = new BigDecimal(String.valueOf(uvResult.get(0).getOrDefault("count", 0))).longValue();
            }
            // js报错率
            String jsErrorTabStr = Constants.front_prefix.concat(FrontAgentType.JS_ERROR.name().toLowerCase());
            List<Map<String, Object>> disCountResult = influxTemplate.influxBuild(dbname).func(jsErrorTabStr, queryCondition, distanceCountKey);
            if (disCountResult != null && !disCountResult.isEmpty()) {
                resp.setJsErrorRate(new BigDecimal(String.valueOf(disCountResult.get(0).getOrDefault("count", 0)))
                        .divide(BigDecimal.valueOf(totalUv),2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue());
            } else {
                resp.setJsErrorRate(0);
            }

            // 静态资源报错率
            String loadRsTabStr = Constants.front_prefix.concat(FrontAgentType.LOADER_RESOURCE.name().toLowerCase());
            List<Map<String, Object>> loadRsResult = influxTemplate.influxBuild(dbname).func(loadRsTabStr, queryCondition, distanceCountKey);
            if (loadRsResult != null && !loadRsResult.isEmpty()) {
                resp.setRsErrorRate(new BigDecimal(String.valueOf(loadRsResult.get(0).getOrDefault("count", 0)))
                        .divide(BigDecimal.valueOf(totalUv),2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue());
            } else {
                resp.setRsErrorRate(0);
            }
        } else {
            resp.setJsErrorRate(0);
            resp.setRsErrorRate(0);
        }

        // API 接口调用报错率
        String apiIvkTabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
        List<Map<String, Object>> apiIvkErrorCountResult = influxTemplate.influxBuild(dbname).func(apiIvkTabStr, queryCondition, distanceCountKey);
        long apiIvkCount = 0L;
        if (apiIvkErrorCountResult != null && !apiIvkErrorCountResult.isEmpty()) {
            apiIvkCount = new BigDecimal(String.valueOf(apiIvkErrorCountResult.get(0).getOrDefault("count", 0))).longValue();
        }
        if (apiIvkCount == 0) {
            resp.setApiErrorRate(0);
        } else {
            QueryCondition errorQry = new QueryCondition("statusText", SqlCondition.ne, "OK");
            errorQry.and(queryCondition);
            List<Map<String, Object>> errorResult = influxTemplate.influxBuild(dbname).func(apiIvkTabStr, errorQry, distanceCountKey);
            if (errorResult != null && !errorResult.isEmpty()) {
                resp.setApiErrorRate(new BigDecimal(String.valueOf(errorResult.get(0).getOrDefault("count", 0)))
                        .divide(BigDecimal.valueOf(apiIvkCount), 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).doubleValue());
            }
        }
        // 健康分计算：js错误率 * 50% + 接口错误 * 20% + 静态资源错误率 * 30%
        BigDecimal jsErrorScore = BigDecimal.valueOf(resp.getJsErrorRate()).multiply(BigDecimal.valueOf(0.5));
        BigDecimal apiErrorScore = BigDecimal.valueOf(resp.getApiErrorRate()).multiply(BigDecimal.valueOf(0.2));
        BigDecimal rsErrorScore = BigDecimal.valueOf(resp.getRsErrorRate()).multiply(BigDecimal.valueOf(0.3));
        int healthScore = 100 - (jsErrorScore.add(apiErrorScore).add(rsErrorScore).setScale(2, RoundingMode.CEILING).intValue());
        resp.setHealthScore(healthScore);
        return resp;
    }


    public JsErrorDetailResp jsErrorDetail(String projectKey, JsErrorDetailReq query) {
        JsErrorDetailResp resp = new JsErrorDetailResp();
        String dbname = endPointService.getDatabaseName(EndPointEnum.FRONT, query.getAppName());
        String tabStr = Constants.front_prefix.concat(FrontAgentType.JS_ERROR.name().toLowerCase());
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbname);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(query.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, query.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"))
                .and("message", SqlCondition.eq, query.getMessage().replaceAll("\'", "\\\\'"));
        QueryFunc lastRawMsg = new LastFunc("messageRaw", "last_message_raw");
        QueryFunc lastKey = new LastFunc("stack", "last_stack");
        List<Map<String, Object>> stackResult = influxBuild.func(tabStr, queryCondition, lastKey, lastRawMsg);
        if (stackResult != null && !stackResult.isEmpty()) {
            resp.setStack(String.valueOf(stackResult.get(0).getOrDefault("last_stack", "")));
            resp.setMessageRaw(String.valueOf(stackResult.get(0).getOrDefault("last_message_raw", "")));
        }

        CountFunc countKey = new CountFunc("customerKey", "count");

        queryCondition.group("time(1h) fill(0) ");
        List<Map<String, Object>> mapList = influxBuild.func(tabStr, queryCondition, countKey);
        if (mapList != null) {
            for (int i = 0; i < mapList.size(); i++) {
                Map<String, Object> funcVal = mapList.get(i);
                String key = String.valueOf(funcVal.getOrDefault("time", "")).replace("T", " ");
                if (key.contains("+")) {
                    key = key.substring(0, key.indexOf("+"));
                }
                resp.getInterval().put(key, new BigDecimal(String.valueOf(funcVal.getOrDefault("count", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        }
        return resp;
    }


    public Map<String, String> customEventType(String projectKey, CustomEventTypeReq req){
        // 将查询结果封装到map中
        Map<String, String> resultMap = new HashMap<>();
        // 获取相应项目对应的influxTemplate
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        // 数据库名
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        String tabStr = Constants.cq_prefix.concat(FrontAgentType.CUSTOM_EVENT.name().toLowerCase()).concat(Constants.day);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        // 如果不需要where子句也必须设置queryCondition的filter属性，否则将抛出NonePointerException异常
        QueryCondition queryCondition = new QueryCondition(new ConditionFilter());
        queryCondition.group("eventType");
        QueryResult queryResult = influxBuild.group(tabStr, queryCondition, new FirstFunc("eventDesc"));
        List<QueryResult.Result> results = queryResult.getResults();
        for(QueryResult.Result result : results) {
            List<QueryResult.Series> seriesList = result.getSeries();
            if (seriesList != null && seriesList.size() != 0) {
                for (QueryResult.Series series : seriesList) {
                    // tag eventType
                    String eventType = series.getTags().get("eventType");
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        resultMap.put(eventType, String.valueOf(values.get(0).get(1)));
                    }
                }
            }
        }
        return resultMap;
    }


    /**
     * 根据事件编码以及起始、终止时间查询customEvent
     * @param projectKey
     * @param req
     * @return
     */
    public Map<String, String> customEvent(String projectKey, CustomEventReq req){
        Map<String, String> resultMap = new LinkedHashMap<>();
        // 获取相应项目对应的influxTemplate
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        // 数据库名
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        String tabStr = Constants.cq_prefix.concat(FrontAgentType.CUSTOM_EVENT.name().toLowerCase()).concat(Constants.day);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        // 解析req中的@Query注解
        QueryCondition queryCondition = QueryHandler.buildCondition(req);
        queryCondition.group(" time(1d) fill(0) ");
        QueryFunc qryFunc = new SumFunc(req.getStatisticType());
        queryCondition.setOrderBy(req.getOrderBy());
        QueryResult queryResult = influxBuild.groupAndOrder(tabStr, queryCondition, qryFunc);
        List<QueryResult.Result> results = queryResult.getResults();
        for(QueryResult.Result result : results) {
            List<QueryResult.Series> seriesList = result.getSeries();
            if (seriesList != null && seriesList.size() != 0) {
                for (QueryResult.Series series : seriesList) {
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        for(List<Object> value : values){
                            LocalDateTime time = LocalDateTimeHandler.convertTimeZoneStringToLocalDateTime(String.valueOf(value.get(0)));
                            // key为记录的时间戳time，value为记录条数
                            resultMap.put((LocalDateTimeHandler.convertLocalDateTimeToStandardDateString(time)), String.valueOf(value.get(1)));
                        }
                    }
                }
            }
        }
        return resultMap;
    }

    /**
     * 根据应用名和用户id获取其下的埋点卡片信息
     * @param query
     * @return
     */
    public List<CustomEventResp> queryCustomEvent(QueryCustomEventReq query){
        query.setUserId(UserContext.get().getId());
        // 解析@Query注解，构建ConditionFilter
        List<ConditionFilter> filters = QueryHandler.buildConditionFilters(query);
        return customEventService.list(filters).stream()
                // 将查询结果转换为CustomEventResp
                .map(customEvent -> new CustomEventResp(customEvent.getId(), customEvent.getEventType(), customEvent.getEventDesc()))
                .collect(Collectors.toList());
    }

    /**
     * 新增用户埋点绑定信息
     * @param req
     * @return 返回新增埋点信息的id
     */
    public boolean addCustomEvent(AddCustomEventReq req){
        // 将新增卡片信息持久化至数据库custom_event
        CustomEvent customEvent = new CustomEvent();
        customEvent.setUserId(UserContext.get().getId());
        customEvent.setAppName(req.getAppName());
        customEvent.setEventType(req.getEventType());
        customEvent.setEventDesc(req.getEventDesc());
        try {
            customEventService.save(customEvent);
        }catch (DuplicateKeyException e){
            throw new SentryException("埋点卡片不得重复添加");
        }
        return true;
    }

    /**
     * 删除用户埋点绑定信息
     * @param ids
     * @return
     */
    public boolean deleteCustomEvent(List<Long> ids){
        return customEventService.removeByIds(ids);
    }

    public FullHttpResponse customEventExport(String projectKey, CustomEventExportReq req) throws UnsupportedEncodingException {
        // 存储导出excel的数据
        ArrayList<CustomEventExcelEntity> list = new ArrayList<>();
        String eventType = req.getEventType(), eventDesc = req.getEventDesc();
        req.setOrderBy(SqlCondition.desc.name());
        Map<String, String> map = customEvent(projectKey, req);
        // 将map转换为list
        map.entrySet().forEach(new Consumer<Map.Entry<String, String>>() {
            @Override
            public void accept(Map.Entry<String, String> entry) {
                CustomEventExcelEntity eventExcel = new CustomEventExcelEntity();
                // 事件编码
                eventExcel.setEventType(eventType);
                // 时间描述
                eventExcel.setEventDesc(eventDesc);
                // 统计时间
                eventExcel.setDate(entry.getKey());
                // 出现次数。截取小数点前的整数
                eventExcel.setCount(entry.getValue().split("[.]")[0]);
                list.add(eventExcel);
            }
        });

        ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
        // 将list导出到excel中。列名在CustomEventExcelEntity类中定义
        // 导出数据量小则无须分批导出
        ExcelWriter excelWriter  = EasyExcel.write(arrayOutputStream, CustomEventExcelEntity.class).build();
        WriteSheet writeSheet = EasyExcel.writerSheet().build();
        excelWriter.write(list, writeSheet);
        excelWriter.finish();

        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.wrappedBuffer(arrayOutputStream.toByteArray()));
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, ContentType.build("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", Charset.forName(UTF_8)));
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        // 设置导出excel文件名
        String encodedFileName = URLEncoder.encode(eventDesc, StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.headers().set(HttpHeaderNames.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");

        return response;
    }

    public Map<String, String> apiElpTimePercentile(String projectKey, ApiPercentileReq req) {
        Map<String, String> resultMap = new ConcurrentHashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.api_prefix.concat(req.getApiName());
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        if (!req.getDate().equals(DateUtil.today())) {
            queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"));
        }
        req.getPercentileList().parallelStream().forEach(pIndex -> {
            QueryFunc queryFunc = new PercentileFunc("elpasedTime", pIndex);
            List<Map<String, Object>> queryResult = influxBuild.func(tabStr, queryCondition, queryFunc);
            if (queryResult != null && !queryResult.isEmpty()) {
                String percentile = new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("percentile", 0))).setScale(2, RoundingMode.CEILING).toPlainString();
                resultMap.put("p"+pIndex, percentile);
            }
        });
        return resultMap;
    }

    // 支持时间范围的API分析接口
    public Map<String, String> apiAnalysisRange(String projectKey, ApiAnalysisRangeReq req) {
        Map<String, String> result = new ConcurrentHashMap<>();

        // 验证时间范围不超过1个月
        DateTime startDate = DateUtil.parse(req.getStartDate(), DatePattern.NORM_DATE_PATTERN);
        DateTime endDate = DateUtil.parse(req.getEndDate(), DatePattern.NORM_DATE_PATTERN);
        if (DateUtil.betweenDay(startDate, endDate, false) > 31) {
            throw new IllegalArgumentException("查询时间范围不能超过31天");
        }

        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);

        // 检查是否包含今天
        boolean includeToday = DateUtil.isSameDay(endDate, new Date());

        if (includeToday && DateUtil.betweenDay(startDate, endDate, false) > 0) {
            // 包含今天且不止今天一天：分别查询历史CQ数据 + 今天实时数据
            DateTime historyEndDate = DateUtil.offsetDay(endDate, -1);
            Map<String, String> historyData = queryApiAnalysisFromCQ(influxBuild, req.getApiName(), startDate, historyEndDate);
            Map<String, String> todayData = queryApiAnalysisRealTime(influxBuild, req.getApiName(), endDate);
            result = mergeApiAnalysisData(historyData, todayData);
        } else if (includeToday) {
            // 只查询今天：使用实时数据
            result = queryApiAnalysisRealTime(influxBuild, req.getApiName(), endDate);
        } else {
            // 不包含今天：直接查询CQ数据汇总
            result = queryApiAnalysisFromCQ(influxBuild, req.getApiName(), startDate, endDate);
        }

        return result;
    }

    // 支持时间范围的API耗时Top统计接口（使用CQ Top数据）
    public List<ApiElpTimeTopRangeResp> apiElpTimeTopRange(String projectKey, ApiElpTimeTopRangeReq req) {
        List<ApiElpTimeTopRangeResp> result = new ArrayList<>();

        // 验证时间范围不超过1个月
        DateTime startDate = DateUtil.parse(req.getStartDate(), DatePattern.NORM_DATE_PATTERN);
        DateTime endDate = DateUtil.parse(req.getEndDate(), DatePattern.NORM_DATE_PATTERN);
        if (DateUtil.betweenDay(startDate, endDate, false) > 31) {
            throw new IllegalArgumentException("查询时间范围不能超过31天");
        }

        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);

        // 检查是否包含今天
        boolean includeToday = DateUtil.isSameDay(endDate, new Date());

        if (includeToday && DateUtil.betweenDay(startDate, endDate, false) > 0) {
            // 包含今天且不止今天一天：分别查询历史CQ数据 + 今天实时数据，然后合并
            DateTime historyEndDate = DateUtil.offsetDay(endDate, -1);
            List<ApiElpTimeTopRangeResp> historyData = queryApiElpTimeTopFromCQWithDate(influxBuild, req.getApiName(), startDate, historyEndDate, req.getTopNum());
            List<ApiElpTimeTopRangeResp> todayData = queryApiElpTimeTopRealTimeWithDate(influxBuild, req.getApiName(), endDate, req.getTopNum());
            result = mergeElpTimeTopDataWithDate(historyData, todayData, req.getTopNum());
        } else if (includeToday) {
            // 只查询今天：使用实时数据
            result = queryApiElpTimeTopRealTimeWithDate(influxBuild, req.getApiName(), endDate, req.getTopNum());
        } else {
            // 不包含今天：直接查询CQ Top数据表
            result = queryApiElpTimeTopFromCQWithDate(influxBuild, req.getApiName(), startDate, endDate, req.getTopNum());
        }

        return result;
    }

    // 支持时间范围的API百分位统计接口（返回每日数据）
    public List<ApiPercentileDailyResp> apiElpTimePercentileRange(String projectKey, ApiPercentileRangeReq req) {
        List<ApiPercentileDailyResp> result = new ArrayList<>();

        // 验证时间范围不超过1个月
        DateTime startDate = DateUtil.parse(req.getStartDate(), DatePattern.NORM_DATE_PATTERN);
        DateTime endDate = DateUtil.parse(req.getEndDate(), DatePattern.NORM_DATE_PATTERN);
        if (DateUtil.betweenDay(startDate, endDate, false) > 31) {
            throw new IllegalArgumentException("查询时间范围不能超过31天");
        }

        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);

        // 按日期循环查询
        DateTime currentDate = startDate;
        while (!currentDate.isAfter(endDate)) {
            ApiPercentileDailyResp dailyResp = new ApiPercentileDailyResp();
            dailyResp.setDate(DateUtil.format(currentDate, DatePattern.NORM_DATE_PATTERN));

            // 检查是否是今天
            boolean isToday = DateUtil.isSameDay(currentDate, new Date());

            if (isToday) {
                // 今天使用实时数据
                Map<String, String> todayData = queryDailyPercentileRealTime(influxBuild, req.getApiName(), currentDate, req.getPercentileList());
                setPercentileData(dailyResp, todayData);
            } else {
                // 历史数据使用CQ
                Map<String, String> historyData = queryDailyPercentileFromCQ(influxBuild, req.getApiName(), currentDate, req.getPercentileList());
                setPercentileData(dailyResp, historyData);
            }

            result.add(dailyResp);
            currentDate = DateUtil.offsetDay(currentDate, 1);
        }

        return result;
    }

    public Map<String, Long> apiElpTimeTop(String projectKey, BackTopQuery req) {
        Map<String, Long> resultMap = new TreeMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.api_prefix.concat(req.getApiName());
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        if (!req.getDate().equals(DateUtil.today())) {
            queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"));
        }
        QueryFunc queryFunc = new TopFunc("elpasedTime", "elpTime", req.getTopNum());
        QueryFunc noneFunc = new NoneFunc("traceID", "tid");
        List<Map<String, Object>> queryResult = influxBuild.func(tabStr, queryCondition, queryFunc, noneFunc);
        if (queryResult != null && !queryResult.isEmpty()) {
            for (Map<String, Object> result : queryResult) {
                String key = result.getOrDefault("tid", "未知").toString();
                Long val = new BigDecimal(result.getOrDefault("elpTime", 0L).toString()).longValue();
                resultMap.put(key, val);
            }
        }
        if (resultMap.size() > 1) {
            resultMap = CollectionUtil.sortByEntry(resultMap, (v1, v2) -> Long.compare((long) v2.getValue(), (long) v1.getValue()));
        }
        return resultMap;
    }

    public Map<String, Long> errorMsgTop(String projectKey, BackTopQuery req) {
        Map<String, Long> resultMap = new TreeMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.api_prefix.concat(req.getApiName());
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        final QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, "yyyy-MM-dd"))
                .and("successed", SqlCondition.eq, "false")
                .and("ruleId", SqlCondition.eq, "0");
        queryCondition.setGroupKey("errorMsg");
        CountFunc countKey = new CountFunc("apiNote", "count");
        QueryResult queryResult = influxBuild.group(tabStr, queryCondition, countKey);
        List<QueryResult.Result> resultList =  queryResult.getResults();
        for(QueryResult.Result results : resultList){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    String tagKey = series.getTags().get("errorMsg");
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        resultMap.put(tagKey, new BigDecimal(String.valueOf(values.get(0).get(1))).longValue());
                    }
                }
            }
        }
        if (resultMap.size() > 1) {
            resultMap = CollectionUtil.sortByEntry(resultMap, (v1, v2) -> Long.compare((long) v2.getValue(), (long) v1.getValue()));
        }
        return resultMap;
    }

    public Map<String, String> apiAnalysis(String projectKey, ApiOverviewReq req) {
        Map<String, String> result = new ConcurrentHashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1d) fill(0) ");
        String tabName = Constants.api_prefix.concat(req.getApiName());
        Arrays.asList(ApiIndexItem.REQ_COUNT, ApiIndexItem.FAIL_COUNT, ApiIndexItem.SUCC_COUNT, ApiIndexItem.ELPTIME_MEAN).parallelStream().forEach(item -> {
            result.put(item.name().toLowerCase(), "0");
            List<Map<String, Object>> queryResult = item.realTimeQuery(influxBuild, req.getApiName(), queryCondition);
            if (queryResult != null && !queryResult.isEmpty()) {
                result.put(item.name().toLowerCase(), new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        });

        QueryFunc meanFunc = new MeanFunc("elpasedTime", "val");
        QueryCondition succCondition = new QueryCondition("successed", SqlCondition.eq, "true");
        succCondition.and(queryCondition);
        List<Map<String, Object>> succMeanResult = influxBuild.func(tabName, succCondition, meanFunc);
        result.put("succ_elptime_mean", "0");
        if (succMeanResult != null && !succMeanResult.isEmpty()) {
            result.put("succ_elptime_mean", new BigDecimal(String.valueOf(succMeanResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
        }
        QueryFunc countFunc = new CountFunc("apiNote", "count");
        String customExpCount = "0";
        QueryCondition customExpQry = new QueryCondition("ruleId", SqlCondition.ne, "0");
        customExpQry.and(queryCondition).and("successed", SqlCondition.eq, "false");
        List<Map<String, Object>> customExpResult = influxBuild.func(tabName, customExpQry, countFunc);
        if (customExpResult != null && !customExpResult.isEmpty()) {
            customExpCount = String.valueOf(customExpResult.get(0).getOrDefault("count", 0));
        }
        String runtimeExpCount = "0";
        QueryCondition runtimeExpQry = new QueryCondition("ruleId", SqlCondition.eq, "0");
        runtimeExpQry.and("successed", SqlCondition.eq, "false").and(queryCondition);
        List<Map<String, Object>> runtimeExpResult = influxBuild.func(tabName, runtimeExpQry, countFunc);
        if (runtimeExpResult != null && !runtimeExpResult.isEmpty()) {
            runtimeExpCount = String.valueOf(runtimeExpResult.get(0).getOrDefault("count", 0));
        }
        result.put("custom_exp_count", customExpCount);
        result.put("runtime_exp_count", runtimeExpCount);
        return result;
    }

    public Map<String, String> apiExpProportion(String projectKey, ApiOverviewReq req) {
        Map<String, String> result = new HashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("successed", SqlCondition.eq, "false").and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("ruleId");
        String tabName = Constants.api_prefix.concat(req.getApiName());
        Map<String, String> excepRuleMap = new HashMap<>();
        excepRuleMap.put("0", "运行时异常");
        List<ExcepRule> excepRules = ruleService.enableList(req.getAppName(), req.getApiName());
        excepRuleMap.putAll(excepRules.stream().collect(Collectors.toMap(m -> String.valueOf(m.getId()), v -> v.getRuleName())));
        QueryFunc countFunc = new CountFunc("apiNote", "count");
        QueryResult queryResult = influxBuild.group(tabName, queryCondition, countFunc);
        for(QueryResult.Result results : queryResult.getResults()){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    String ruleName = excepRuleMap.getOrDefault(series.getTags().get("ruleId"), "未知异常");
                    result.put(ruleName, "0");
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        result.put(ruleName, String.valueOf(values.get(0).get(1)));
                    }
                }
            }
        }
        return result;
    }

    public Map<String, String> apiExpTimeGroup(String projectKey, ApiOverviewReq req) {
        Map<String, String> result = new LinkedHashMap<>();
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, req.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        DateTime nextDate = DateUtil.offsetDay(DateUtil.parse(req.getDate(), DatePattern.NORM_DATE_PATTERN), 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, req.getDate());
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1h) fill(0) ");
        List<Map<String, Object>> queryResult = ApiIndexItem.FAIL_COUNT.realTimeQuery(influxBuild, req.getApiName(), queryCondition);
        if (queryResult != null) {
            for (int i = 0; i < queryResult.size(); i++) {
                Map<String, Object> funcVal = queryResult.get(i);
                String key = String.valueOf(funcVal.getOrDefault("time", "")).replace("T", " ");
                if (key.contains("+")) {
                    key = key.substring(0, key.indexOf("+"));
                }
                result.put(key, new BigDecimal(String.valueOf(funcVal.getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        }
        return result;
    }

    public List<CustomEventComplexResp> customEventComplex(String projectKey, CustomEventComplexReq req) {
        List<CustomEventComplexResp> resultList = new ArrayList<>();
        // 获取相应项目对应的influxTemplate
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        // 数据库名
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        String tabStr = Constants.cq_prefix.concat(FrontAgentType.CUSTOM_EVENT.name().toLowerCase()).concat(Constants.day);
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        // 解析req中的@Query注解
        QueryCondition queryCondition = QueryHandler.buildCondition(req);
        queryCondition.group("eventType");
        // 统计 pv、uv、puv(pid次数)
        FirstFunc descFunc = new FirstFunc("eventDesc", "eventDesc");
        SumFunc pvFunc = new SumFunc("pv");
        SumFunc uvFunc = new SumFunc("uv");
        SumFunc puvFunc = new SumFunc("puv");
        QueryResult queryResult = influxBuild.group(tabStr, queryCondition, pvFunc, uvFunc, puvFunc, descFunc);
        List<QueryResult.Result> results = queryResult.getResults();
        CustomEventComplexResp data;
        for(QueryResult.Result result : results) {
            List<QueryResult.Series> seriesList = result.getSeries();
            if (seriesList != null && seriesList.size() != 0) {
                for (QueryResult.Series series : seriesList) {
                    // tag eventType
                    String eventType = series.getTags().get("eventType");
                    data = new CustomEventComplexResp();
                    data.setEventType(eventType);
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        data.setPv(NumberUtil.parseLong(String.valueOf(values.get(0).get(1))));
                        data.setUv(NumberUtil.parseLong(String.valueOf(values.get(0).get(2))));
                        data.setPuv(values.get(0).get(3) == null ? 0 : NumberUtil.parseLong(String.valueOf(values.get(0).get(3))));
                        data.setEventDesc(String.valueOf(values.get(0).get(4)));
                    }
                    resultList.add(data);
                }
            }
        }
        return resultList;
    }

    public FullHttpResponse customEventComplexExport(String projectKey, CustomEventComplexReq req)  throws UnsupportedEncodingException {
        // 获取所有事件类型
        Map<String, String> eventType = customEventType(projectKey, req);
        ByteArrayOutputStream arrayOutputStream = new ByteArrayOutputStream();
        ExcelWriter excelWriter  = EasyExcel.write(arrayOutputStream).build();
        // 声明sheet
        WriteSheet statisticsSheet = EasyExcel.writerSheet(1, "埋点统计表").registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).head(CustomEventExcelEntity.class).build();
        WriteSheet detailSheet = EasyExcel.writerSheet(2, "埋点明细表").registerWriteHandler(new LongestMatchColumnWidthStyleStrategy()).build();
        // 查询明细记录
        int curPage = 1;
        PageResult<com.luke.sentry.server.entity.front.CustomEvent> eventDetail = null;
        req.setPageSize(500);
        // 明细表头
        detailSheet.setHead(getDetailHead(projectKey, req));
        do {
            req.setPage(curPage);
            eventDetail = getCustomEventDetail(projectKey, req);
            List<List<String>> dataList = new ArrayList<>();
            eventDetail.getRecords().forEach(detail -> {
                List<String> rowList = new ArrayList<>();
                rowList.add(DateUtil.format(detail.getTime(), DatePattern.NORM_DATETIME_PATTERN));
                rowList.add(detail.getEventType());
                rowList.add(detail.getEventDesc());
                rowList.add(detail.getUserId());
                rowList.add(detail.getPid());
                try {
                    JSONObject eventDataJson = JSONObject.parseObject(detail.getEventData());
                    if (eventDataJson != null && eventDataJson.containsKey("extraData")) {
                        JSONArray extraData = eventDataJson.getJSONArray("extraData");
                        if (!extraData.isEmpty()) {
                            for (int i = 0; i < extraData.size(); i++) {
                                rowList.add(extraData.getJSONObject(i).getString("value"));
                            }
                        }
                    }
                } catch (Exception e) {
                    log.warn("自定义事件数据解析异常：{}", detail.getEventData());
                }
                dataList.add(rowList);
            });
            // 写入sheet
            excelWriter.write(dataList, detailSheet);
        } while (eventDetail.getPages() >= ++curPage);
        // 事件统计
        if (req.getEventType() == null || req.getEventType().isEmpty()) {
            req.setEventType(ListUtil.toList(eventType.keySet()));
        }
        req.getEventType().forEach(event -> {
            List<CustomEventExcelEntity> dataList = new ArrayList<>();
            // 存储导出excel的数据
            CustomEventReq eventReq = new CustomEventReq();
            eventReq.setEventType(event);
            eventReq.setAppName(req.getAppName());
            eventReq.setBeginDate(req.getBeginDate());
            eventReq.setEndDate(req.getEndDate());
            eventReq.setOrderBy(SqlCondition.desc.name());
            Map<String, String> map = customEvent(projectKey, eventReq);
            String eventDesc = eventType.get(event);
            map.forEach((k,v) -> {
                CustomEventExcelEntity eventExcel = new CustomEventExcelEntity();
                // 事件编码
                eventExcel.setEventType(event);
                // 时间描述
                eventExcel.setEventDesc(eventDesc);
                // 统计时间
                eventExcel.setDate(k);
                // 出现次数。截取小数点前的整数
                eventExcel.setCount(v.split("[.]")[0]);
                dataList.add(eventExcel);
            });
            if (!dataList.isEmpty()) excelWriter.write(dataList, statisticsSheet);
        });
        excelWriter.finish();
        FullHttpResponse response = new DefaultFullHttpResponse(HttpVersion.HTTP_1_1, HttpResponseStatus.OK, Unpooled.wrappedBuffer(arrayOutputStream.toByteArray()));
        response.headers().set(HttpHeaderNames.CONTENT_TYPE, ContentType.build("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet", Charset.forName(UTF_8)));
        response.headers().set(HttpHeaderNames.CONTENT_LENGTH, response.content().readableBytes());
        // 设置导出excel文件名
        String encodedFileName = URLEncoder.encode("自定义事件数据", StandardCharsets.UTF_8.name()).replaceAll("\\+", "%20");
        response.headers().set(HttpHeaderNames.CONTENT_DISPOSITION, "attachment;filename*=utf-8''" + encodedFileName + ".xlsx");
        return response;
    }

    private List<List<String>> getDetailHead(String projectKey, CustomEventComplexReq req) {
        List<List<String>> detailHeads = new ArrayList<>();
        detailHeads.add(Collections.singletonList("时间"));
        detailHeads.add(Collections.singletonList("事件编码"));
        detailHeads.add(Collections.singletonList("事件名称"));
        detailHeads.add(Collections.singletonList("账号"));
        detailHeads.add(Collections.singletonList("PUV"));
        // 扩展列，自定义表头
        // 获取相应项目对应的influxTemplate
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        // 数据库名
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        String tabStr = Constants.front_prefix.concat(FrontAgentType.CUSTOM_EVENT.name().toLowerCase());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        // 解析req中的@Query注解
        QueryCondition queryCondition = QueryHandler.buildCondition(req);
        queryCondition.and("eventData", SqlCondition.like, "extraData");
        com.luke.sentry.server.entity.front.CustomEvent extraEvent = influxBuild.getOne(tabStr, queryCondition, com.luke.sentry.server.entity.front.CustomEvent.class);
        if (extraEvent != null) {
            JSONObject eventDataJson = JSONObject.parseObject(extraEvent.getEventData());
            JSONArray extraData = eventDataJson.getJSONArray("extraData");
            if (extraData != null && !extraData.isEmpty()) {
                // 表头扩展
                for (int i = 0; i < extraData.size(); i++) {
                    detailHeads.add(Collections.singletonList(extraData.getJSONObject(i).getString("title")));
                }
            }
        }
        return detailHeads;
    }

    public PageResult<com.luke.sentry.server.entity.front.CustomEvent> getCustomEventDetail(String projectKey, CustomEventComplexReq req) {
        // 获取相应项目对应的influxTemplate
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        // 数据库名
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, req.getAppName());
        String tabStr = Constants.front_prefix.concat(FrontAgentType.CUSTOM_EVENT.name().toLowerCase());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        // 解析req中的@Query注解
        QueryCondition queryCondition = QueryHandler.buildCondition(req);
        return influxBuild.page(tabStr, queryCondition, req.getPage(), req.getPageSize(), com.luke.sentry.server.entity.front.CustomEvent.class);
    }

    // 从CQ查询API分析数据
    private Map<String, String> queryApiAnalysisFromCQ(InfluxTemplate.Builder influxBuild, String apiName, DateTime startDate, DateTime endDate) {
        Map<String, String> result = new ConcurrentHashMap<>();
        String cqTable = Constants.cq_prefix.concat(apiName).concat(Constants.day);

        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(startDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.offsetDay(endDate, 1), DatePattern.NORM_DATE_PATTERN));

        // 并行查询各项指标（使用365d保留策略）
        CompletableFuture<Long> reqCountFuture = CompletableFuture.supplyAsync(() -> {
            QueryFunc sumFunc = new SumFunc("req_count", "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, sumFunc);
            return queryResult != null && !queryResult.isEmpty() ?
                new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).longValue() : 0L;
        });

        CompletableFuture<Long> succCountFuture = CompletableFuture.supplyAsync(() -> {
            QueryFunc sumFunc = new SumFunc("succ_count", "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, sumFunc);
            return queryResult != null && !queryResult.isEmpty() ?
                new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).longValue() : 0L;
        });

        CompletableFuture<Long> failCountFuture = CompletableFuture.supplyAsync(() -> {
            QueryFunc sumFunc = new SumFunc("fail_count", "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, sumFunc);
            return queryResult != null && !queryResult.isEmpty() ?
                new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).longValue() : 0L;
        });

        CompletableFuture<Long> runtimeExpCountFuture = CompletableFuture.supplyAsync(() -> {
            QueryFunc sumFunc = new SumFunc("runtime_exp_count", "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, sumFunc);
            return queryResult != null && !queryResult.isEmpty() ?
                new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).longValue() : 0L;
        });

        CompletableFuture<Long> customExpCountFuture = CompletableFuture.supplyAsync(() -> {
            QueryFunc sumFunc = new SumFunc("custom_exp_count", "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, sumFunc);
            return queryResult != null && !queryResult.isEmpty() ?
                new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).longValue() : 0L;
        });

        // 使用加权平均计算平均耗时
        CompletableFuture<BigDecimal> elpTimeMeanFuture = CompletableFuture.supplyAsync(() -> {
            try {
                // 查询所有天的数据进行加权平均计算
                QueryCondition dailyQueryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(startDate, DatePattern.NORM_DATE_PATTERN));
                dailyQueryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.offsetDay(endDate, 1), DatePattern.NORM_DATE_PATTERN));
                dailyQueryCondition.group("time(1d)"); // 按天分组，确保获取每天的数据
                QueryFunc elptimeMeanFunc = new FirstFunc("elptime_mean", "elptime_mean");
                QueryFunc reqCountFunc = new FirstFunc("req_count", "req_count");
                List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", dailyQueryCondition, elptimeMeanFunc, reqCountFunc);

                if (queryResult != null && !queryResult.isEmpty()) {
                    BigDecimal totalWeightedTime = BigDecimal.ZERO;
                    BigDecimal totalRequests = BigDecimal.ZERO;

                    for (Map<String, Object> row : queryResult) {
                        // 安全地获取数值，处理null情况
                        Object meanObj = row.get("elptime_mean");
                        Object countObj = row.get("req_count");

                        BigDecimal dailyMean = BigDecimal.ZERO;
                        BigDecimal dailyCount = BigDecimal.ZERO;

                        if (meanObj != null) {
                            try {
                                dailyMean = new BigDecimal(String.valueOf(meanObj));
                            } catch (NumberFormatException e) {
                                log.warn("elptime_mean数值转换异常，使用默认值0：{}", meanObj);
                            }
                        }

                        if (countObj != null) {
                            try {
                                dailyCount = new BigDecimal(String.valueOf(countObj));
                            } catch (NumberFormatException e) {
                                log.warn("req_count数值转换异常，使用默认值0：{}", countObj);
                            }
                        }

                        if (dailyCount.compareTo(BigDecimal.ZERO) > 0 && dailyMean.compareTo(BigDecimal.ZERO) > 0) {
                            totalWeightedTime = totalWeightedTime.add(dailyMean.multiply(dailyCount));
                            totalRequests = totalRequests.add(dailyCount);
                        }
                    }

                    return totalRequests.compareTo(BigDecimal.ZERO) > 0 ?
                        totalWeightedTime.divide(totalRequests, 2, RoundingMode.CEILING) : BigDecimal.ZERO;
                }
            } catch (Exception e) {
                log.error("计算加权平均耗时异常", e);
            }
            return BigDecimal.ZERO;
        });

        // 使用加权平均计算成功请求平均耗时
        CompletableFuture<BigDecimal> succElpTimeMeanFuture = CompletableFuture.supplyAsync(() -> {
            try {
                // 查询所有天的数据进行加权平均计算
                QueryCondition dailyQueryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(startDate, DatePattern.NORM_DATE_PATTERN));
                dailyQueryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.offsetDay(endDate, 1), DatePattern.NORM_DATE_PATTERN));
                dailyQueryCondition.group("time(1d)"); // 按天分组，确保获取每天的数据
                QueryFunc succElptimeMeanFunc = new FirstFunc("succ_elptime_mean", "succ_elptime_mean");
                QueryFunc succCountFunc = new FirstFunc("succ_count", "succ_count");
                List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", dailyQueryCondition, succElptimeMeanFunc, succCountFunc);

                if (queryResult != null && !queryResult.isEmpty()) {
                    BigDecimal totalWeightedTime = BigDecimal.ZERO;
                    BigDecimal totalSuccRequests = BigDecimal.ZERO;

                    for (Map<String, Object> row : queryResult) {
                        // 安全地获取数值，处理null情况
                        Object meanObj = row.get("succ_elptime_mean");
                        Object countObj = row.get("succ_count");

                        BigDecimal dailyMean = BigDecimal.ZERO;
                        BigDecimal dailyCount = BigDecimal.ZERO;

                        if (meanObj != null) {
                            try {
                                dailyMean = new BigDecimal(String.valueOf(meanObj));
                            } catch (NumberFormatException e) {
                                log.warn("succ_elptime_mean数值转换异常，使用默认值0：{}", meanObj);
                            }
                        }

                        if (countObj != null) {
                            try {
                                dailyCount = new BigDecimal(String.valueOf(countObj));
                            } catch (NumberFormatException e) {
                                log.warn("succ_count数值转换异常，使用默认值0：{}", countObj);
                            }
                        }

                        if (dailyCount.compareTo(BigDecimal.ZERO) > 0 && dailyMean.compareTo(BigDecimal.ZERO) > 0) {
                            totalWeightedTime = totalWeightedTime.add(dailyMean.multiply(dailyCount));
                            totalSuccRequests = totalSuccRequests.add(dailyCount);
                        }
                    }

                    return totalSuccRequests.compareTo(BigDecimal.ZERO) > 0 ?
                        totalWeightedTime.divide(totalSuccRequests, 2, RoundingMode.CEILING) : BigDecimal.ZERO;
                }
            } catch (Exception e) {
                log.error("计算成功请求加权平均耗时异常", e);
            }
            return BigDecimal.ZERO;
        });

        try {
            result.put("req_count", String.valueOf(reqCountFuture.get()));
            result.put("succ_count", String.valueOf(succCountFuture.get()));
            result.put("fail_count", String.valueOf(failCountFuture.get()));
            result.put("runtime_exp_count", String.valueOf(runtimeExpCountFuture.get()));
            result.put("custom_exp_count", String.valueOf(customExpCountFuture.get()));
            result.put("elptime_mean", elpTimeMeanFuture.get().setScale(2, RoundingMode.CEILING).toPlainString());
            result.put("succ_elptime_mean", succElpTimeMeanFuture.get().setScale(2, RoundingMode.CEILING).toPlainString());

            log.info("从CQ数据查询到（使用加权平均）：{}", result);
        } catch (Exception e) {
            log.error("查询CQ数据异常", e);
        }

        return result;
    }

    // 查询今天实时API分析数据
    private Map<String, String> queryApiAnalysisRealTime(InfluxTemplate.Builder influxBuild, String apiName, DateTime date) {
        Map<String, String> result = new ConcurrentHashMap<>();
        String tabName = Constants.api_prefix.concat(apiName);

        DateTime nextDate = DateUtil.offsetDay(date, 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(date, DatePattern.NORM_DATE_PATTERN));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));
        queryCondition.group("time(1d) fill(0) ");

        // 使用原有的实时查询逻辑
        Arrays.asList(ApiIndexItem.REQ_COUNT, ApiIndexItem.FAIL_COUNT, ApiIndexItem.SUCC_COUNT, ApiIndexItem.ELPTIME_MEAN).parallelStream().forEach(item -> {
            result.put(item.name().toLowerCase(), "0");
            List<Map<String, Object>> queryResult = item.realTimeQuery(influxBuild, apiName, queryCondition);
            if (queryResult != null && !queryResult.isEmpty()) {
                result.put(item.name().toLowerCase(), new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            }
        });

        // 成功请求平均耗时
        QueryFunc meanFunc = new MeanFunc("elpasedTime", "val");
        QueryCondition succCondition = new QueryCondition("successed", SqlCondition.eq, "true");
        succCondition.and(queryCondition);
        List<Map<String, Object>> succMeanResult = influxBuild.func(tabName, succCondition, meanFunc);
        result.put("succ_elptime_mean", "0");
        if (succMeanResult != null && !succMeanResult.isEmpty()) {
            result.put("succ_elptime_mean", new BigDecimal(String.valueOf(succMeanResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
        }

        // 运行时异常数
        QueryFunc countFunc = new CountFunc("apiNote", "count");
        QueryCondition runtimeExpQry = new QueryCondition("ruleId", SqlCondition.eq, "0");
        runtimeExpQry.and("successed", SqlCondition.eq, "false").and(queryCondition);
        List<Map<String, Object>> runtimeExpResult = influxBuild.func(tabName, runtimeExpQry, countFunc);
        result.put("runtime_exp_count", "0");
        if (runtimeExpResult != null && !runtimeExpResult.isEmpty()) {
            result.put("runtime_exp_count", String.valueOf(runtimeExpResult.get(0).getOrDefault("count", 0)));
        }

        // 自定义异常数
        QueryCondition customExpQry = new QueryCondition("ruleId", SqlCondition.ne, "0");
        customExpQry.and(queryCondition).and("successed", SqlCondition.eq, "false");
        List<Map<String, Object>> customExpResult = influxBuild.func(tabName, customExpQry, countFunc);
        result.put("custom_exp_count", "0");
        if (customExpResult != null && !customExpResult.isEmpty()) {
            result.put("custom_exp_count", String.valueOf(customExpResult.get(0).getOrDefault("count", 0)));
        }

        log.info("从今天实时数据查询到：{}", result);

        return result;
    }

    // 合并历史数据和今天数据
    private Map<String, String> mergeApiAnalysisData(Map<String, String> historyData, Map<String, String> todayData) {
        Map<String, String> result = new ConcurrentHashMap<>();

        // 累加数值型字段
        String[] countFields = {"req_count", "succ_count", "fail_count", "runtime_exp_count", "custom_exp_count"};
        for (String field : countFields) {
            long historyVal = new BigDecimal(historyData.getOrDefault(field, "0")).longValue();
            long todayVal = new BigDecimal(todayData.getOrDefault(field, "0")).longValue();
            result.put(field, String.valueOf(historyVal + todayVal));
        }

        // 计算加权平均耗时
        long totalReq = new BigDecimal(result.get("req_count")).longValue();
        long totalSucc = new BigDecimal(result.get("succ_count")).longValue();

        if (totalReq > 0) {
            BigDecimal historyElpTime = new BigDecimal(historyData.getOrDefault("elptime_mean", "0"));
            BigDecimal todayElpTime = new BigDecimal(todayData.getOrDefault("elptime_mean", "0"));
            long historyReq = new BigDecimal(historyData.getOrDefault("req_count", "0")).longValue();
            long todayReq = new BigDecimal(todayData.getOrDefault("req_count", "0")).longValue();

            BigDecimal weightedAvg = historyElpTime.multiply(BigDecimal.valueOf(historyReq))
                .add(todayElpTime.multiply(BigDecimal.valueOf(todayReq)))
                .divide(BigDecimal.valueOf(totalReq), 2, RoundingMode.CEILING);
            result.put("elptime_mean", weightedAvg.toPlainString());
        } else {
            result.put("elptime_mean", "0");
        }

        if (totalSucc > 0) {
            BigDecimal historySuccElpTime = new BigDecimal(historyData.getOrDefault("succ_elptime_mean", "0"));
            BigDecimal todaySuccElpTime = new BigDecimal(todayData.getOrDefault("succ_elptime_mean", "0"));
            long historySucc = new BigDecimal(historyData.getOrDefault("succ_count", "0")).longValue();
            long todaySucc = new BigDecimal(todayData.getOrDefault("succ_count", "0")).longValue();

            BigDecimal weightedAvg = historySuccElpTime.multiply(BigDecimal.valueOf(historySucc))
                .add(todaySuccElpTime.multiply(BigDecimal.valueOf(todaySucc)))
                .divide(BigDecimal.valueOf(totalSucc), 2, RoundingMode.CEILING);
            result.put("succ_elptime_mean", weightedAvg.toPlainString());
        } else {
            result.put("succ_elptime_mean", "0");
        }

        return result;
    }

    // 从CQ查询每日百分位数据
    private Map<String, String> queryDailyPercentileFromCQ(InfluxTemplate.Builder influxBuild, String apiName, DateTime date, List<Integer> percentileList) {
        Map<String, String> result = new ConcurrentHashMap<>();
        String cqTable = Constants.cq_prefix.concat(apiName).concat(Constants.day);

        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(date, DatePattern.NORM_DATE_PATTERN));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.offsetDay(date, 1), DatePattern.NORM_DATE_PATTERN));

        percentileList.parallelStream().forEach(pIndex -> {
            QueryFunc queryFunc = new FirstFunc("p" + pIndex, "val");
            List<Map<String, Object>> queryResult = influxBuild.funcWithRP(cqTable, "365d", queryCondition, queryFunc);
            if (queryResult != null && !queryResult.isEmpty()) {
                result.put("p" + pIndex, new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("val", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            } else {
                result.put("p" + pIndex, "0");
            }
        });

        return result;
    }

    // 查询今天实时百分位数据
    private Map<String, String> queryDailyPercentileRealTime(InfluxTemplate.Builder influxBuild, String apiName, DateTime date, List<Integer> percentileList) {
        Map<String, String> result = new ConcurrentHashMap<>();
        String tabStr = Constants.api_prefix.concat(apiName);

        DateTime nextDate = DateUtil.offsetDay(date, 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(date, DatePattern.NORM_DATE_PATTERN));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));

        percentileList.parallelStream().forEach(pIndex -> {
            QueryFunc queryFunc = new PercentileFunc("elpasedTime", pIndex);
            List<Map<String, Object>> queryResult = influxBuild.func(tabStr, queryCondition, queryFunc);
            if (queryResult != null && !queryResult.isEmpty()) {
                result.put("p" + pIndex, new BigDecimal(String.valueOf(queryResult.get(0).getOrDefault("percentile", "0"))).setScale(2, RoundingMode.CEILING).toPlainString());
            } else {
                result.put("p" + pIndex, "0");
            }
        });

        return result;
    }

    // 设置百分位数据到响应对象
    private void setPercentileData(ApiPercentileDailyResp resp, Map<String, String> data) {
        resp.setP50(data.getOrDefault("p50", "0"));
        resp.setP75(data.getOrDefault("p75", "0"));
        resp.setP90(data.getOrDefault("p90", "0"));
        resp.setP95(data.getOrDefault("p95", "0"));
        resp.setP99(data.getOrDefault("p99", "0"));
    }

    // 从CQ Top数据表查询API耗时Top数据（历史数据，包含日期信息）
    private List<ApiElpTimeTopRangeResp> queryApiElpTimeTopFromCQWithDate(InfluxTemplate.Builder influxBuild, String apiName, DateTime startDate, DateTime endDate, int topNum) {
        List<ApiElpTimeTopRangeResp> result = new ArrayList<>();

        try {
            // 查询CQ生成的Top数据表（使用365d保留策略）
            String topTableName = Constants.cq_prefix.concat(apiName).concat("_top10").concat(Constants.day);

            QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(startDate, DatePattern.NORM_DATE_PATTERN));
            queryCondition.and("time", SqlCondition.lt, DateUtil.format(DateUtil.offsetDay(endDate, 1), DatePattern.NORM_DATE_PATTERN));

            // 查询所有数据包含时间戳
            QueryFunc topFunc = new TopFunc("top_elptime", "max_elptime", topNum * 10); // 查询更多数据以便后续处理
            NoneFunc traceIdFunc = new NoneFunc("traceID", "traceID");
            NoneFunc timeFunc = new NoneFunc("time", "time");

            List<Map<String, Object>> topResult = influxBuild.funcWithRP(topTableName, "365d", queryCondition, topFunc, traceIdFunc, timeFunc);

            if (topResult != null) {
                for (Map<String, Object> funcVal : topResult) {
                    String traceId = String.valueOf(funcVal.getOrDefault("traceID", ""));
                    Long elpTime = new BigDecimal(String.valueOf(funcVal.getOrDefault("max_elptime", "0"))).longValue();
                    String timeStr = String.valueOf(funcVal.getOrDefault("time", ""));

                    if (elpTime > 0 && !traceId.isEmpty() && !"null".equals(traceId)) {
                        // 解析时间并格式化为日期
                        String date = timeStr;
                        if (timeStr.contains("T")) {
                            date = timeStr.substring(0, timeStr.indexOf("T"));
                        }
                        result.add(new ApiElpTimeTopRangeResp(traceId, elpTime, date));
                    }
                }

                // 按耗时降序排序并取前topNum个
                result = result.stream()
                    .sorted((a, b) -> Long.compare(b.getElapsedTime(), a.getElapsedTime()))
                    .limit(topNum)
                    .collect(Collectors.toList());
            }

            log.info("从CQ汇聚数据查询到{}条Top数据（包含日期）", result.size());

        } catch (Exception e) {
            log.error("查询CQ Top数据异常", e);
        }

        return result;
    }

    // 查询今天实时API耗时Top数据（包含日期信息）
    private List<ApiElpTimeTopRangeResp> queryApiElpTimeTopRealTimeWithDate(InfluxTemplate.Builder influxBuild, String apiName, DateTime date, int topNum) {
        List<ApiElpTimeTopRangeResp> result = new ArrayList<>();
        String tabStr = Constants.api_prefix.concat(apiName);

        DateTime nextDate = DateUtil.offsetDay(date, 1);
        QueryCondition queryCondition = new QueryCondition("time", SqlCondition.ge, DateUtil.format(date, DatePattern.NORM_DATE_PATTERN));
        queryCondition.and("time", SqlCondition.lt, DateUtil.format(nextDate, DatePattern.NORM_DATE_PATTERN));

        QueryFunc queryFunc = new TopFunc("elpasedTime", "elpTime", topNum);
        NoneFunc traceIdFunc = new NoneFunc("traceID", "traceID");
        List<Map<String, Object>> queryResult = influxBuild.func(tabStr, queryCondition, queryFunc, traceIdFunc);

        if (queryResult != null) {
            String dateStr = DateUtil.format(date, DatePattern.NORM_DATE_PATTERN);
            for (Map<String, Object> funcVal : queryResult) {
                String traceId = String.valueOf(funcVal.getOrDefault("traceID", ""));
                Long elpTime = new BigDecimal(String.valueOf(funcVal.getOrDefault("elpTime", "0"))).longValue();
                if (elpTime > 0 && !traceId.isEmpty()) {
                    result.add(new ApiElpTimeTopRangeResp(traceId, elpTime, dateStr));
                }
            }
        }
        log.info("从今天实时数据查询到{}条Top数据（包含日期）", result.size());

        return result;
    }

    // 合并历史Top数据和今天实时数据（包含日期信息）
    private List<ApiElpTimeTopRangeResp> mergeElpTimeTopDataWithDate(List<ApiElpTimeTopRangeResp> historyData, List<ApiElpTimeTopRangeResp> todayData, int topNum) {
        List<ApiElpTimeTopRangeResp> result = new ArrayList<>();

        // 合并所有数据
        List<ApiElpTimeTopRangeResp> allData = new ArrayList<>();
        allData.addAll(historyData);
        allData.addAll(todayData);

        // 按耗时降序排序，从所有数据中取前topNum个
        result = allData.stream()
            .sorted((a, b) -> Long.compare(b.getElapsedTime(), a.getElapsedTime())) // 降序排列
            .limit(topNum)
            .collect(Collectors.toList());

        log.info("合并数据（包含日期）：历史{}条 + 今天{}条 = 总{}条，最终取Top{}条",
                 historyData.size(), todayData.size(), allData.size(), result.size());

        return result;
    }
}
