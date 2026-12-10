package com.luke.sentry.server.service.impl;

import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.ApiEntity;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.UserIdInfo;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class ApiCollectServiceImpl implements CollectService<ApiEntity> {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService endPointService;

    /**
     * API 写入 Influx 线程池核心线程数
     */
    @Value("${back.influx.write.pool.core-size:180}")
    private int influxWritePoolCoreSize;

    /**
     * genCQ 异步线程池核心线程数
     */
    @Value("${back.influx.cq.pool.core-size:10}")
    private int influxCqPoolCoreSize;

    /**
     * 端到端延时拆解日志（performance.debug.log）
     */
    @Value("${performance.debug.log:false}")
    private boolean performanceDebugLog;

    @Override
    public void submit(ApiEntity entity) {
        batchSubmit(Arrays.asList(entity));
    }

    private ThreadPoolExecutor executor;
    /** 专门跑 genCQ 的线程池，避免 CQ 创建/检查拖住主写入线程，减少队列等待 */
    private ThreadPoolExecutor cqExecutor;

    /**
     * 队列大小
     */
    private static final int QUEUE_SIZE = 30000;

    @PostConstruct
    public void init() {
        int writeThreads = Math.max(1, influxWritePoolCoreSize);
        int cqThreads = Math.max(1, influxCqPoolCoreSize);
        executor = new ThreadPoolExecutor(writeThreads, writeThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(QUEUE_SIZE), new DefaultThreadFactory("api-influxdb-write", false), new ThreadPoolExecutor.CallerRunsPolicy());
        cqExecutor = new ThreadPoolExecutor(cqThreads, cqThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(QUEUE_SIZE), new DefaultThreadFactory("api-influxdb-cq", false), new ThreadPoolExecutor.CallerRunsPolicy());
        log.info("ApiCollectServiceImpl thread pools: api.collector.influx.write.pool.core-size={}, api.collector.influx.cq.pool.core-size={}",
                writeThreads, cqThreads);
    }

    @Override
    public void batchSubmit(List<ApiEntity> entityList) {
        Map<String, List<ApiEntity>> appGroup = entityList.stream().collect(Collectors.groupingBy(k -> k.getAppName()));
        appGroup.entrySet().forEach(app -> {
            List<ApiEntity> list = app.getValue();
            long submitToPoolTimeMs = System.currentTimeMillis();
            list.forEach(e -> e.setSubmitToPoolTime(new Date(submitToPoolTimeMs)));
            executor.submit(() -> {
                long poolStartTimeMs = System.currentTimeMillis();
                list.forEach(e -> e.setPoolStartProcessTime(new Date(poolStartTimeMs)));
                Date ingestTime = new Date();
                list.forEach(e -> e.setIngestTime(ingestTime));
                ApiEntity apiEntity = list.get(0);
                String projectKey = list.get(0).getProjectKey();
                String appKey = app.getKey();
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
                String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, appKey);
                InfluxTemplate.Builder dbClient = influxTemplate.influxBuild(dbName).createDBIfNotExists("48h");
                dbClient.batchInsert(list);
                long influxdbDoneTimeMs = System.currentTimeMillis();
                list.forEach(e -> e.setInfluxdbDoneTime(new Date(influxdbDoneTimeMs)));
                Set<String> apiSet = list.stream().map(ApiEntity::getTargetApi).collect(Collectors.toSet());
                cqExecutor.submit(() -> {
                    try {
                        InfluxTemplate.Builder cqDbClient = influxTemplateFactory.getInfluxTemplate(projectKey).influxBuild(dbName).createDBIfNotExists("48h");
                        // 不在 CQ 线程池内部再 parallelStream，避免额外并发导致 InfluxDB 侧被放大冲击
                        apiSet.forEach(api -> genCQ(cqDbClient, api));
                    } catch (Exception e) {
                        log.warn("genCQ async error, projectKey={}, appKey={}", projectKey, appKey, e);
                    }
                });
                long kafkaToConsumeDelayMs = apiEntity.getKafkaConsumeTime() != null && apiEntity.getOutTime() != null
                        ? apiEntity.getKafkaConsumeTime().getTime() - apiEntity.getOutTime().getTime() : -1L;
                long submitToProcessDelayMs = poolStartTimeMs - submitToPoolTimeMs;
                long influxdbCostMs = influxdbDoneTimeMs - poolStartTimeMs;
                Object kafkaDelayDisplay = kafkaToConsumeDelayMs >= 0 ? kafkaToConsumeDelayMs : "N/A";
                if (performanceDebugLog) {
                    int writeQueueSize = executor.getQueue().size();
                    int cqQueueSize = cqExecutor.getQueue().size();
                    log.info("接口请求时间:{} 接口完成时间:{} kafka消费时间:{} influxdb插入时间:{} list数量:{} " +
                                    "到kafka消费延时:{}ms 提交线程池到线程池处理时间:{}ms influxdb处理耗时:{}ms 写入线程池队列大小:{} cq线程池队列大小:{} 对象信息:{}",
                            DateUtil.format(new Date(apiEntity.getEntryTime() / 1000000), "yyyy-MM-dd HH:mm:ss.SSS"),
                            DateUtil.format(apiEntity.getOutTime(), "yyyy-MM-dd HH:mm:ss.SSS"),
                            apiEntity.getKafkaConsumeTime() != null ? DateUtil.format(apiEntity.getKafkaConsumeTime(), "yyyy-MM-dd HH:mm:ss.SSS") : "N/A",
                            DateUtil.format(ingestTime, "yyyy-MM-dd HH:mm:ss.SSS"),
                            list.size(),
                            kafkaDelayDisplay,
                            submitToProcessDelayMs,
                            influxdbCostMs,
                            writeQueueSize,
                            cqQueueSize,
                            JSON.toJSON(list));
                }
            });
        });
    }


    /**
     * 生产CQ
     */
    public void genCQ(InfluxTemplate.Builder dbClient, String apiKey) {

        String apiHour = Constants.cq_prefix.concat(apiKey).concat(Constants.hour);
        String apiDay = Constants.cq_prefix.concat(apiKey).concat(Constants.day);

        // ========== 按小时聚合（保留90天）==========

        // 总请求数
        String apiReqCountCQ = String.format("cq_%s_reqCount", apiKey);
        if (!dbClient.existCQ(apiReqCountCQ)) {
            ContinuousQuery reqCQHour = new ContinuousQuery();
            reqCQHour.setName(apiReqCountCQ);
            reqCQHour.setSource(Constants.api_prefix.concat(apiKey));
            reqCQHour.setInto(apiHour);
            CountFunc countFunc = new CountFunc("apiNote", "req_count");
            reqCQHour.setFunc(countFunc);
            reqCQHour.setInterval("1h");
            dbClient.createCQ(reqCQHour);
        }

        // 成功请求数
        String apiSuccCountCQ = String.format("cq_%s_succCount", apiKey);
        if (!dbClient.existCQ(apiSuccCountCQ)) {
            ContinuousQuery succCQHour = new ContinuousQuery();
            succCQHour.setName(apiSuccCountCQ);
            succCQHour.setSource(Constants.api_prefix.concat(apiKey));
            succCQHour.setInto(apiHour);
            CountFunc succCountFunc = new CountFunc("apiNote", "succ_count");
            succCQHour.setQueryCondition(new QueryCondition("successed", SqlCondition.eq, "true"));
            succCQHour.setFunc(succCountFunc);
            succCQHour.setInterval("1h");
            dbClient.createCQ(succCQHour);
        }

        // 异常请求数
        String apiFailCount = String.format("cq_%s_failCount", apiKey);
        if (!dbClient.existCQ(apiFailCount)) {
            ContinuousQuery failCQHour = new ContinuousQuery();
            failCQHour.setName(apiFailCount);
            failCQHour.setSource(Constants.api_prefix.concat(apiKey));
            failCQHour.setInto(apiHour);
            CountFunc failCountFunc = new CountFunc("apiNote", "fail_count");
            failCQHour.setQueryCondition(new QueryCondition("successed", SqlCondition.eq, "false"));
            failCQHour.setFunc(failCountFunc);
            failCQHour.setInterval("1h");
            dbClient.createCQ(failCQHour);
        }

        // 平均耗时
        String elpTimeCQ = String.format("cq_%s_elpMean", apiKey);
        if (!dbClient.existCQ(elpTimeCQ)) {
            ContinuousQuery elpasedTimeCQHour = new ContinuousQuery();
            elpasedTimeCQHour.setName(elpTimeCQ);
            elpasedTimeCQHour.setSource(Constants.api_prefix.concat(apiKey));
            elpasedTimeCQHour.setInto(apiHour);
            MeanFunc meanFunc = new MeanFunc("elpasedTime", "elptime_mean");
            elpasedTimeCQHour.setFunc(meanFunc);
            elpasedTimeCQHour.setInterval("1h");
            dbClient.createCQ(elpasedTimeCQHour);
        }

        // ========== 按天聚合（保留1年）==========
        // 每日总请求数
        String apiReqCountDayCQ = String.format("cq_%s_reqCount_day", apiKey);
        if (!dbClient.existCQ(apiReqCountDayCQ)) {
            // 先确保365d保留策略存在（createRP内部已有存在性检查）
            String rpName365d = dbClient.createRP("365d", false);
            ContinuousQuery reqCQDay = new ContinuousQuery();
            reqCQDay.setName(apiReqCountDayCQ);
            reqCQDay.setSource(Constants.api_prefix.concat(apiKey));
            reqCQDay.setInto(apiDay);
            reqCQDay.setRetentionPolicy("365d");
            CountFunc countFunc = new CountFunc("apiNote", "req_count");
            reqCQDay.setFunc(countFunc);
            reqCQDay.setInterval("24h");
            dbClient.createCQ(reqCQDay);
        }

        // 每日成功请求数
        String apiSuccCountDayCQ = String.format("cq_%s_succCount_day", apiKey);
        if (!dbClient.existCQ(apiSuccCountDayCQ)) {
            ContinuousQuery succCQDay = new ContinuousQuery();
            succCQDay.setName(apiSuccCountDayCQ);
            succCQDay.setSource(Constants.api_prefix.concat(apiKey));
            succCQDay.setInto(apiDay);
            succCQDay.setRetentionPolicy("365d");
            CountFunc succCountFunc = new CountFunc("apiNote", "succ_count");
            succCQDay.setQueryCondition(new QueryCondition("successed", SqlCondition.eq, "true"));
            succCQDay.setFunc(succCountFunc);
            succCQDay.setInterval("24h");
            dbClient.createCQ(succCQDay);
        }

        // 每日失败请求数
        String apiFailCountDayCQ = String.format("cq_%s_failCount_day", apiKey);
        if (!dbClient.existCQ(apiFailCountDayCQ)) {
            ContinuousQuery failCQDay = new ContinuousQuery();
            failCQDay.setName(apiFailCountDayCQ);
            failCQDay.setSource(Constants.api_prefix.concat(apiKey));
            failCQDay.setInto(apiDay);
            failCQDay.setRetentionPolicy("365d");
            CountFunc failCountFunc = new CountFunc("apiNote", "fail_count");
            failCQDay.setQueryCondition(new QueryCondition("successed", SqlCondition.eq, "false"));
            failCQDay.setFunc(failCountFunc);
            failCQDay.setInterval("24h");
            dbClient.createCQ(failCQDay);
        }

        // 每日平均耗时
        String elpTimeDayCQ = String.format("cq_%s_elpMean_day", apiKey);
        if (!dbClient.existCQ(elpTimeDayCQ)) {
            ContinuousQuery elpTimeCQDay = new ContinuousQuery();
            elpTimeCQDay.setName(elpTimeDayCQ);
            elpTimeCQDay.setSource(Constants.api_prefix.concat(apiKey));
            elpTimeCQDay.setInto(apiDay);
            elpTimeCQDay.setRetentionPolicy("365d");
            MeanFunc meanFunc = new MeanFunc("elpasedTime", "elptime_mean");
            elpTimeCQDay.setFunc(meanFunc);
            elpTimeCQDay.setInterval("24h");
            dbClient.createCQ(elpTimeCQDay);
        }

        // 每日运行时异常数
        String runtimeExpDayCQ = String.format("cq_%s_runtimeExp_day", apiKey);
        if (!dbClient.existCQ(runtimeExpDayCQ)) {
            ContinuousQuery runtimeExpCQ = new ContinuousQuery();
            runtimeExpCQ.setName(runtimeExpDayCQ);
            runtimeExpCQ.setSource(Constants.api_prefix.concat(apiKey));
            runtimeExpCQ.setInto(apiDay);
            runtimeExpCQ.setRetentionPolicy("365d");
            CountFunc countFunc = new CountFunc("apiNote", "runtime_exp_count");
            QueryCondition condition = new QueryCondition("ruleId", SqlCondition.eq, "0");
            condition.and("successed", SqlCondition.eq, "false");
            runtimeExpCQ.setQueryCondition(condition);
            runtimeExpCQ.setFunc(countFunc);
            runtimeExpCQ.setInterval("24h");
            dbClient.createCQ(runtimeExpCQ);
        }

        // 每日自定义异常数
        String customExpDayCQ = String.format("cq_%s_customExp_day", apiKey);
        if (!dbClient.existCQ(customExpDayCQ)) {
            ContinuousQuery customExpCQ = new ContinuousQuery();
            customExpCQ.setName(customExpDayCQ);
            customExpCQ.setSource(Constants.api_prefix.concat(apiKey));
            customExpCQ.setInto(apiDay);
            customExpCQ.setRetentionPolicy("365d");
            CountFunc countFunc = new CountFunc("apiNote", "custom_exp_count");
            QueryCondition condition = new QueryCondition("ruleId", SqlCondition.ne, "0");
            condition.and("successed", SqlCondition.eq, "false");
            customExpCQ.setQueryCondition(condition);
            customExpCQ.setFunc(countFunc);
            customExpCQ.setInterval("24h");
            dbClient.createCQ(customExpCQ);
        }

        // 每日成功请求平均耗时
        String succElpDayCQ = String.format("cq_%s_succElp_day", apiKey);
        if (!dbClient.existCQ(succElpDayCQ)) {
            ContinuousQuery succElpCQ = new ContinuousQuery();
            succElpCQ.setName(succElpDayCQ);
            succElpCQ.setSource(Constants.api_prefix.concat(apiKey));
            succElpCQ.setInto(apiDay);
            succElpCQ.setRetentionPolicy("365d");
            MeanFunc meanFunc = new MeanFunc("elpasedTime", "succ_elptime_mean");
            QueryCondition condition = new QueryCondition("successed", SqlCondition.eq, "true");
            succElpCQ.setQueryCondition(condition);
            succElpCQ.setFunc(meanFunc);
            succElpCQ.setInterval("24h");
            dbClient.createCQ(succElpCQ);
        }

        // ========== 百分位持续查询（按天聚合，保留1年）==========

        // P50百分位
        String p50DayCQ = String.format("cq_%s_p50_day", apiKey);
        if (!dbClient.existCQ(p50DayCQ)) {
            ContinuousQuery p50CQ = new ContinuousQuery();
            p50CQ.setName(p50DayCQ);
            p50CQ.setSource(Constants.api_prefix.concat(apiKey));
            p50CQ.setInto(apiDay);
            p50CQ.setRetentionPolicy("365d");
            PercentileFunc percentileFunc = new PercentileFunc("elpasedTime", "p50", 50);
            p50CQ.setFunc(percentileFunc);
            p50CQ.setInterval("24h");
            dbClient.createCQ(p50CQ);
        }

        // P75百分位
        String p75DayCQ = String.format("cq_%s_p75_day", apiKey);
        if (!dbClient.existCQ(p75DayCQ)) {
            ContinuousQuery p75CQ = new ContinuousQuery();
            p75CQ.setName(p75DayCQ);
            p75CQ.setSource(Constants.api_prefix.concat(apiKey));
            p75CQ.setInto(apiDay);
            p75CQ.setRetentionPolicy("365d");
            PercentileFunc percentileFunc = new PercentileFunc("elpasedTime", "p75", 75);
            p75CQ.setFunc(percentileFunc);
            p75CQ.setInterval("24h");
            dbClient.createCQ(p75CQ);
        }

        // P90百分位
        String p90DayCQ = String.format("cq_%s_p90_day", apiKey);
        if (!dbClient.existCQ(p90DayCQ)) {
            ContinuousQuery p90CQ = new ContinuousQuery();
            p90CQ.setName(p90DayCQ);
            p90CQ.setSource(Constants.api_prefix.concat(apiKey));
            p90CQ.setInto(apiDay);
            p90CQ.setRetentionPolicy("365d");
            PercentileFunc percentileFunc = new PercentileFunc("elpasedTime", "p90", 90);
            p90CQ.setFunc(percentileFunc);
            p90CQ.setInterval("24h");
            dbClient.createCQ(p90CQ);
        }

        // P95百分位
        String p95DayCQ = String.format("cq_%s_p95_day", apiKey);
        if (!dbClient.existCQ(p95DayCQ)) {
            ContinuousQuery p95CQ = new ContinuousQuery();
            p95CQ.setName(p95DayCQ);
            p95CQ.setSource(Constants.api_prefix.concat(apiKey));
            p95CQ.setInto(apiDay);
            p95CQ.setRetentionPolicy("365d");
            PercentileFunc percentileFunc = new PercentileFunc("elpasedTime", "p95", 95);
            p95CQ.setFunc(percentileFunc);
            p95CQ.setInterval("24h");
            dbClient.createCQ(p95CQ);
        }

        // P99百分位
        String p99DayCQ = String.format("cq_%s_p99_day", apiKey);
        if (!dbClient.existCQ(p99DayCQ)) {
            ContinuousQuery p99CQ = new ContinuousQuery();
            p99CQ.setName(p99DayCQ);
            p99CQ.setSource(Constants.api_prefix.concat(apiKey));
            p99CQ.setInto(apiDay);
            p99CQ.setRetentionPolicy("365d");
            PercentileFunc percentileFunc = new PercentileFunc("elpasedTime", "p99", 99);
            p99CQ.setFunc(percentileFunc);
            p99CQ.setInterval("24h");
            dbClient.createCQ(p99CQ);
        }

        // ========== 每日Top10耗时持续查询（保留1年）==========

        // 每日Top10最耗时接口（保存具体traceID）
        String topElpDayCQ = String.format("cq_%s_top10_day", apiKey);
        String topTableName = Constants.cq_prefix.concat(apiKey).concat("_top10").concat(Constants.day);
        if (!dbClient.existCQ(topElpDayCQ)) {
            ComplexContinuousQuery topElpCQ = new ComplexContinuousQuery();
            topElpCQ.setName(topElpDayCQ);
            topElpCQ.setSource(Constants.api_prefix.concat(apiKey));
            topElpCQ.setInto(topTableName);
            topElpCQ.setRetentionPolicy("365d");

            // 使用TopFunc获取每天耗时最高的10个请求
            TopFunc topFunc = new TopFunc("elpasedTime", "top_elptime", 10);
            NoneFunc traceIdFunc = new NoneFunc("traceID", "traceID");

            QueryFunc[] funcs = {topFunc, traceIdFunc};
            topElpCQ.setFuncs(funcs);
            topElpCQ.setInterval("24h");
            dbClient.createCQ(topElpCQ);
        }

    }

    @Override
    public boolean userSupple(UserIdInfo userIdInfo) {
        return false;
    }
}
