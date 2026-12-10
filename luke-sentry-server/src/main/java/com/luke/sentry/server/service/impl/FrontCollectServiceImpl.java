package com.luke.sentry.server.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.date.DateUtil;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.UserIdInfo;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.server.entity.front.FrontMonitorEntity;
import com.luke.sentry.server.entity.RespCodeEnum;
import com.luke.sentry.server.entity.front.FrontViewEntity;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.FrontRequestTiming;
import com.luke.sentry.server.service.common.AppListService;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import io.netty.util.concurrent.DefaultThreadFactory;
import java.util.List;
import java.util.Date;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javax.annotation.PostConstruct;
import javax.annotation.PreDestroy;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;
import java.util.HashSet;
import java.util.concurrent.BlockingQueue;

@Slf4j
@Component
public class FrontCollectServiceImpl implements CollectService<FrontMonitorEntity> {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService endPointService;

    @Autowired
    private AppListService appListService;

    /**
     * 前端写入队列：由 Netty work 线程快速入队，Influx 写入在批量 worker 中完成
     */
    private BlockingQueue<FrontWriteItem> writeQueue;

    /**
     * 批量写入 worker 线程池（跑 batchWriteLoop 的长任务）
     */
    private ThreadPoolExecutor batchWriteExecutor;

    /** 专门跑 genCQ 的线程池，避免 CQ 创建/检查拖慢前端 influxdb 写入 */
    private ThreadPoolExecutor cqExecutor;

    /**
     * 是否开启端到端拆解日志
     */
    @Value("${performance.debug.log:false}")
    private boolean performanceDebugLog;

    /**
     * 前端写入 Influx 线程池核心线程数（配置项：front.influx.write.pool.core-size）
     */
    @Value("${front.influx.write.pool.core-size:150}")
    private int frontInfluxWritePoolCoreSize;

    /**
     * 前端 genCQ 异步线程池核心线程数（配置项：front.influx.cq.pool.core-size）
     */
    @Value("${front.influx.cq.pool.core-size:8}")
    private int frontInfluxCqPoolCoreSize;


    /**
     * 队列大小
     */
    private static final int QUEUE_SIZE = 30000;

    /**
     * 批量写入：每批最多多少条（建议 <= 500，InfluxTemplate 内部也按 500 分页）
     */
    @Value("${front.influx.write.batch.max-size:500}")
    private int frontInfluxBatchMaxSize;

    /**
     * 批量写入：凑批最大等待时间（ms）
     */
    @Value("${front.influx.write.batch.max-wait-ms:20}")
    private int frontInfluxBatchMaxWaitMs;

    private static class FrontWriteItem {
        private final FrontMonitorEntity entity;
        private final String projectKey;
        private final String dbName;
        private final FrontAgentType agentType;
        private final long enqueueTimeMs;
        private final long nettyBodyReadyMs;

        private FrontWriteItem(FrontMonitorEntity entity, String projectKey, String dbName, FrontAgentType agentType, long enqueueTimeMs,
                               long nettyBodyReadyMs) {
            this.entity = entity;
            this.projectKey = projectKey;
            this.dbName = dbName;
            this.agentType = agentType;
            this.enqueueTimeMs = enqueueTimeMs;
            this.nettyBodyReadyMs = nettyBodyReadyMs;
        }
    }

    /**
     * hanppenTime 可能为纳秒写入 Date，getTime() 会偏大；与 influx 完成时间对齐到毫秒口径。
     */
    private static long normalizeClientTimeMs(long clientRaw, long influxDoneTimeMs) {
        long clientTimeMs = clientRaw;
        if (clientTimeMs > influxDoneTimeMs + 60_000L) {
            clientTimeMs = clientRaw / 1_000_000L;
        }
        return clientTimeMs;
    }

    @PostConstruct
    public void init() {
        int workerThreads = Math.max(1, frontInfluxWritePoolCoreSize);
        int cqThreads = Math.max(1, frontInfluxCqPoolCoreSize);

        writeQueue = new LinkedBlockingQueue<>(Math.max(1, QUEUE_SIZE));

        // 批量写入 worker：用线程池统一管理长驻任务
        batchWriteExecutor = new ThreadPoolExecutor(
                workerThreads,
                workerThreads,
                0L,
                TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(Math.max(1, workerThreads)),
                new DefaultThreadFactory("front-influxdb-batch-write", false),
                new ThreadPoolExecutor.DiscardPolicy()
        );
        for (int i = 0; i < workerThreads; i++) {
            batchWriteExecutor.submit(this::batchWriteLoop);
        }

        cqExecutor = new ThreadPoolExecutor(cqThreads, cqThreads,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(Math.max(1, QUEUE_SIZE)), new DefaultThreadFactory("front-influxdb-cq", false), new ThreadPoolExecutor.DiscardPolicy());

        log.info("FrontCollectServiceImpl batch workers: workerThreads={}, writeQueueSize={}, cqThreads={}, cqQueueSize={}",
                workerThreads, QUEUE_SIZE, cqThreads, QUEUE_SIZE);
    }

    @PreDestroy
    public void destroy() {
        try {
            if (batchWriteExecutor != null) {
                batchWriteExecutor.shutdownNow();
            }
        } catch (Exception ignore) {
        }
        try {
            if (cqExecutor != null) {
                cqExecutor.shutdownNow();
            }
        } catch (Exception ignore) {
        }
    }

    @Override
    public void submit(FrontMonitorEntity entity) {
        // entity.getMetaData().getWebMonitorId()获取appName。根据appName获取相应的项目
        String projectKey = appListService.resolveProjectKey(entity.getMetaData().getWebMonitorId(), EndPointEnum.FRONT);
        if (projectKey == null) {
            log.warn("通过：{}，无法找到应用所属项目 entity:{}", entity.getMetaData().getWebMonitorId(),JSON.toJSON(entity));
            throw new SentryException(RespCodeEnum.DATA_ERROR);
        }
        // 获取数据库名 = appName + "_" + "front"。说明每个app对应一个数据库
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, entity.getMetaData().getWebMonitorId());
        FrontAgentType agentType = entity.getAgentType();

        long enqueueTimeMs = System.currentTimeMillis();
        FrontRequestTiming.recordEnqueueTimeMs(enqueueTimeMs);
        Long nettyBodyReadyMsObj = FrontRequestTiming.getNettyBodyReadyMs();
        long nettyBodyReadyMs = nettyBodyReadyMsObj != null ? nettyBodyReadyMsObj : -1L;
        FrontWriteItem item = new FrontWriteItem(entity, projectKey, dbName, agentType, enqueueTimeMs, nettyBodyReadyMs);
        boolean offered = writeQueue.offer(item);
        if (!offered && performanceDebugLog) {
            log.warn("front writeQueue full, discarding entity. queueSize={}/{} uri? webMonitorId={}",
                    writeQueue.size(), QUEUE_SIZE, entity.getMetaData().getWebMonitorId());
        }
    }

    /**
     * 批量写入 worker：从 writeQueue 取数据并在内存中凑批，然后用 batchInsert 写入 Influx。
     * 这样避免每个请求都走单点 insert（吞吐会差一个数量级）。
     */
    private void batchWriteLoop() {
        while (true) {
            try {
                FrontWriteItem first = writeQueue.take();
                long batchStartMs = System.currentTimeMillis();
                long deadlineMs = batchStartMs + frontInfluxBatchMaxWaitMs;

                ArrayList<FrontWriteItem> batchItems = new ArrayList<>();
                batchItems.add(first);

                while (batchItems.size() < frontInfluxBatchMaxSize) {
                    long remainingWait = deadlineMs - System.currentTimeMillis();
                    if (remainingWait <= 0) break;
                    FrontWriteItem next = writeQueue.poll(remainingWait, TimeUnit.MILLISECONDS);
                    if (next == null) break;
                    batchItems.add(next);
                }

                // 按 projectKey + dbName 分组，分别批量写入
                Map<String, ArrayList<FrontWriteItem>> groups = new HashMap<>();
                for (FrontWriteItem it : batchItems) {
                    String key = it.projectKey + "|" + it.dbName;
                    groups.computeIfAbsent(key, k -> new ArrayList<>()).add(it);
                }

                long influxCostMsTotal = 0L;
                long parseCostMsTotal = 0L;
                long e2eLatencyMaxMs = -1L; // influx真实完成 - hanppenTime（批内最大）
                long hanppenToNettyBodyReadyMaxMs = -1L; // hanppenTime -> Netty读完body（上游nginx/k6链路，批内最大）
                long nettyBodyReadyToEnqueueMaxMs = -1L; // Netty读完body -> 写入队列（应用内 Netty/Controller，批内最大）
                long maxEnqueueToInfluxStartMs = -1L; // 入队 → 本组 batchInsert 开始前（批内最大，跨多组时含前序组处理）
                long firstInfluxStartMs = 0L; // 本批第一次调用 batchInsert 前的墙钟时间

                for (ArrayList<FrontWriteItem> groupItems : groups.values()) {
                    if (groupItems == null || groupItems.isEmpty()) continue;
                    FrontWriteItem sample = groupItems.get(0);

                    InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(sample.projectKey);
                    InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(sample.dbName);

                    HashSet<FrontAgentType> agentTypesInBatch = new HashSet<>();
                    ArrayList<Object> agentObjList = new ArrayList<>(groupItems.size());
                    ArrayList<Long> groupClientTimeMsList = new ArrayList<>(groupItems.size());
                    Date ingestTimeForGroup = new Date();
                    long ingestTimeMs = ingestTimeForGroup.getTime();
                    long groupParseStartMs = System.currentTimeMillis();
                    for (FrontWriteItem it : groupItems) {
                        if (it.nettyBodyReadyMs > 0L) {
                            long v = it.enqueueTimeMs - it.nettyBodyReadyMs;
                            if (v > nettyBodyReadyToEnqueueMaxMs) {
                                nettyBodyReadyToEnqueueMaxMs = v;
                            }
                        }
                        agentTypesInBatch.add(it.agentType);
                        Object agentObj = JSON.parseObject(
                                it.entity.getAgentData().replaceAll("\n|\\\\n|\\\\\\\\n", " "),
                                it.agentType.getType());
                        it.entity.getMetaData().setUploadType(it.agentType.name().toLowerCase());
                        BeanUtil.copyProperties(it.entity.getMetaData(), agentObj);

                        if (agentObj instanceof com.luke.sentry.server.entity.front.FrontMetaEntity) {
                            com.luke.sentry.server.entity.front.FrontMetaEntity meta =
                                    (com.luke.sentry.server.entity.front.FrontMetaEntity) agentObj;
                            // 优先使用源数据中的 hanppenTime
                            long groupClientTimeMs = -1L;
                            if (it.entity.getMetaData() != null && it.entity.getMetaData().getHanppenTime() != null) {
                                long clientRaw = it.entity.getMetaData().getHanppenTime().getTime();
                                groupClientTimeMs = normalizeClientTimeMs(clientRaw, ingestTimeMs);
                            } else if (meta.getHanppenTime() != null) {
                                long clientRaw = meta.getHanppenTime().getTime();
                                groupClientTimeMs = normalizeClientTimeMs(clientRaw, ingestTimeMs);
                            }
                            if (groupClientTimeMs > 0L && it.nettyBodyReadyMs > 0L) {
                                long h2n = it.nettyBodyReadyMs - groupClientTimeMs;
                                if (h2n > hanppenToNettyBodyReadyMaxMs) {
                                    hanppenToNettyBodyReadyMaxMs = h2n;
                                }
                            }
                            groupClientTimeMsList.add(groupClientTimeMs);
                            meta.setIngestTime(ingestTimeForGroup);
                        }

                        agentObjList.add(agentObj);
                    }

                    long groupParseEndMs = System.currentTimeMillis();
                    parseCostMsTotal += (groupParseEndMs - groupParseStartMs);

                    long influxStartMs = System.currentTimeMillis();
                    if (firstInfluxStartMs == 0L) {
                        firstInfluxStartMs = influxStartMs;
                    }
                    for (FrontWriteItem it : groupItems) {
                        long v = influxStartMs - it.enqueueTimeMs;
                        if (v > maxEnqueueToInfluxStartMs) {
                            maxEnqueueToInfluxStartMs = v;
                        }
                    }
                    influxBuild.createDBIfNotExists("90d").batchInsert(agentObjList);
                    long influxDoneMs = System.currentTimeMillis();
                    influxCostMsTotal += (influxDoneMs - influxStartMs);
                    for (Long clientTimeMs : groupClientTimeMsList) {
                        if (clientTimeMs != null && clientTimeMs > 0L) {
                            long e2eMs = influxDoneMs - clientTimeMs;
                            if (e2eMs > e2eLatencyMaxMs) {
                                e2eLatencyMaxMs = e2eMs;
                            }
                        }
                    }

                    // CQ 创建/检查也按批次触发（去重），异步执行，避免拖慢写入 worker
                    if (!agentTypesInBatch.isEmpty()) {
                        cqExecutor.submit(() -> {
                            try {
                                InfluxTemplate.Builder cqInfluxBuild = influxTemplateFactory.getInfluxTemplate(sample.projectKey)
                                        .influxBuild(sample.dbName);
                                cqInfluxBuild.createDBIfNotExists("90d");
                                for (FrontAgentType type : agentTypesInBatch) {
                                    genCQ(cqInfluxBuild, type);
                                }
                            } catch (Exception e) {
                                log.warn("front batch genCQ async error, projectKey={}, dbName={}", sample.projectKey, sample.dbName, e);
                            }
                        });
                    }
                }

                if (performanceDebugLog) {
                    // 批首条：从写入队列到 worker take 返回（仅反映首条在 writeQueue 中等待，不等同于批内最大入队等待）
                    long firstItemEnqueueToTakeMs = batchStartMs - first.enqueueTimeMs;
                    long takeToFirstInfluxStartMs = firstInfluxStartMs > 0L ? (firstInfluxStartMs - batchStartMs) : -1L;
                    int writeQueueSize = writeQueue.size();
                    int cqQueueSize = cqExecutor != null ? cqExecutor.getQueue().size() : 0;
                    long appProcessApproxMs = (nettyBodyReadyToEnqueueMaxMs > 0L ? nettyBodyReadyToEnqueueMaxMs : 0L)
                            + (maxEnqueueToInfluxStartMs > 0L ? maxEnqueueToInfluxStartMs : 0L)
                            + (influxCostMsTotal > 0L ? influxCostMsTotal : 0L);

                    // 两段拆解：A上游链路（hanppenTime->Netty读完body + Netty读完body->入队）B应用内处理（入队->线程池->Influx）
                    // 端到端(hanppenTime->Influx完成,max)使用 batchInsert 完成后的真实墙钟时间计算。
                    log.info("前端批量写入 | batchSize={} | 端到端(hanppenTime→Influx完成,max)={}ms | A上游链路={}ms = A1(Netty接收到信息 - hanppenTime, max)={}ms + A2(Netty接收到信息→入队, max)={}ms | B应用内处理(近似)={}ms = B1 入队→开始Influx(max)={}ms + B2 Influx写入(本批累加)={}ms | 辅助: 解析(累加)={}ms 批首条_入队到take={}ms take到首次Influx={}ms | 队列 writeQueue={} cqQueue={} webMonitorId={}",
                            batchItems.size(),
                            e2eLatencyMaxMs,
                            (hanppenToNettyBodyReadyMaxMs > 0L ? hanppenToNettyBodyReadyMaxMs : 0L)
                                    + (nettyBodyReadyToEnqueueMaxMs > 0L ? nettyBodyReadyToEnqueueMaxMs : 0L),
                            hanppenToNettyBodyReadyMaxMs,
                            nettyBodyReadyToEnqueueMaxMs,
                            appProcessApproxMs,
                            maxEnqueueToInfluxStartMs,
                            influxCostMsTotal,
                            parseCostMsTotal,
                            firstItemEnqueueToTakeMs,
                            takeToFirstInfluxStartMs,
                            writeQueueSize,
                            cqQueueSize,
                            first.entity.getMetaData().getWebMonitorId());
                    if (e2eLatencyMaxMs > 4000L || hanppenToNettyBodyReadyMaxMs > 4000L || nettyBodyReadyToEnqueueMaxMs > 4000L
                            || maxEnqueueToInfluxStartMs > 4000L || influxCostMsTotal > 4000L
                            || parseCostMsTotal > 4000L || firstItemEnqueueToTakeMs > 4000L) {
                        log.warn("延时超4秒 前端批量写入 | batchSize={} | 端到端(hanppenTime→Influx完成,max)={}ms | A上游链路={}ms = A1(Netty接收到信息 - hanppenTime, max)={}ms + A2(Netty接收到信息→入队, max)={}ms | B应用内处理(近似)={}ms = B1 入队→开始Influx(max)={}ms + B2 Influx写入(本批累加)={}ms | 辅助: 解析(累加)={}ms 批首条_入队到take={}ms take到首次Influx={}ms | 队列 writeQueue={} cqQueue={} webMonitorId={}",
                                batchItems.size(),
                                e2eLatencyMaxMs,
                                (hanppenToNettyBodyReadyMaxMs > 0L ? hanppenToNettyBodyReadyMaxMs : 0L)
                                        + (nettyBodyReadyToEnqueueMaxMs > 0L ? nettyBodyReadyToEnqueueMaxMs : 0L),
                                hanppenToNettyBodyReadyMaxMs,
                                nettyBodyReadyToEnqueueMaxMs,
                                appProcessApproxMs,
                                maxEnqueueToInfluxStartMs,
                                influxCostMsTotal,
                                parseCostMsTotal,
                                firstItemEnqueueToTakeMs,
                                takeToFirstInfluxStartMs,
                                writeQueueSize,
                                cqQueueSize,
                                first.entity.getMetaData().getWebMonitorId());
                    }
                }
            } catch (InterruptedException ie) {
                Thread.currentThread().interrupt();
                log.error("线程中断", ie);
                return;
            } catch (Throwable e) {
                log.error("插入异常 front batchWriteLoop error", e);
            }
        }
    }

    @Override
    public void batchSubmit(List<FrontMonitorEntity> entityList) {
        entityList.parallelStream().forEach(f -> submit(f));
    }


    @Override
    public boolean userSupple(UserIdInfo userIdInfo) {
        boolean result = false;
        String projectKey = appListService.getProjectKey(userIdInfo.getAppName());
        if (projectKey == null) {
            log.warn("userSupple 通过：{}，无法找到应用所属项目 userIdInfo:{}", userIdInfo.getAppName(),JSON.toJSON(userIdInfo));
            return result;
        }
        InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(projectKey);
        String dbName = endPointService.getDatabaseName(EndPointEnum.FRONT, userIdInfo.getAppName());
        InfluxTemplate.Builder influxBuild = influxTemplate.influxBuild(dbName);
        String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
        // 转义JS特殊字符：单引号、双引号等
        String customerKey = StringEscapeUtils.escapeHtml4(userIdInfo.getCustomerKey());
        QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
        queryCondition.and("time", SqlCondition.ge, DateUtil.today())
                .and("customerKey", SqlCondition.eq, customerKey);
        List<FrontViewEntity> mapList = influxBuild.query(tabStr, queryCondition, FrontViewEntity.class);
        for (FrontViewEntity entity : mapList) {
            if (StringUtils.isBlank(entity.getUserId())) {
                entity.setUploadType(FrontAgentType.PV_UV.name().toLowerCase());
                entity.setWebMonitorId(userIdInfo.getAppName());
                entity.setUserId(userIdInfo.getUserId());
                entity.setHanppenTime(entity.getTime());
                // 数据更新（覆盖）
                influxBuild.insert(entity);
                result = true;
            }
        }
        return result;
    }

    /**
     * 持续查询创建
     * @param dbClient
     * @param agentType
     */
    public void genCQ(InfluxTemplate.Builder dbClient, FrontAgentType agentType) {
        String interval = "1h";
        String baseHour = Constants.cq_prefix.concat("base").concat(Constants.hour);
        String baseDay =  Constants.cq_prefix.concat("base").concat(Constants.day);
        if (agentType == FrontAgentType.PV_UV) {
            // PV 数
            String pvCountCQ = "cq_pv_count";
            if (!dbClient.existCQ(pvCountCQ)) {
                ContinuousQuery pvCQHour = new ContinuousQuery();
                // cq名。cq_pv_count
                pvCQHour.setName(pvCountCQ);
                // cq源数据库名
                pvCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                // cq新数据库名。[cq]base_hour
                pvCQHour.setInto(baseHour);
                // select count("customerKey") as "pv_count"。功能函数
                CountFunc countFunc = new CountFunc("customerKey", "pv_count");
                pvCQHour.setFunc(countFunc);
                // group by time(interval)。间隔时间
                pvCQHour.setInterval(interval);
                // 查询条件。
                pvCQHour.setQueryCondition(new QueryCondition("type", SqlCondition.eq, "PV"));
                dbClient.createCQ(pvCQHour);
            }

            // UV 数
            String uvCountCQ = "cq_uv_count";
            if (!dbClient.existCQ(uvCountCQ)) {
                ContinuousQuery uvCQHour = new ContinuousQuery();
                uvCQHour.setName(uvCountCQ);
                uvCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                uvCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc(null, "uv_count");
                DistinctFunc distinctFunc = new DistinctFunc("customerKey");
                // 嵌套功能函数。select count(distinct("customerKey")) as "uv_count"
                countFunc.setNestedFunc(distinctFunc);
                uvCQHour.setFunc(countFunc);
                uvCQHour.setInterval(interval);
                uvCQHour.setQueryCondition(new QueryCondition("type", SqlCondition.eq, "UV"));
                dbClient.createCQ(uvCQHour);
            }

            // IP 数
            String IPCountCQ = "cq_ip_count";
            if (!dbClient.existCQ(IPCountCQ)) {
                ContinuousQuery ipCQDay = new ContinuousQuery();
                ipCQDay.setName(IPCountCQ);
                ipCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                ipCQDay.setInto(Constants.cq_prefix.concat("ip_top").concat(Constants.day));
                CountFunc ipCountFunc = new CountFunc(null, "ip_count");
                DistinctFunc distinctFunc = new DistinctFunc("monitorIp");
                ipCountFunc.setNestedFunc(distinctFunc);
                ipCQDay.setFunc(ipCountFunc);
                ipCQDay.setInterval("1d,-8h");
                dbClient.createCQ(ipCQDay);
            }
            // 新用户
            String nUVCountCQ = "cq_nuv_count";
            if (!dbClient.existCQ(nUVCountCQ)) {
                ContinuousQuery nUVCountCQDay = new ContinuousQuery();
                nUVCountCQDay.setName(nUVCountCQ);
                nUVCountCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                nUVCountCQDay.setInto(baseDay);
                CountFunc countFunc = new CountFunc(null, "nuv_count");
                DistinctFunc distinctFunc = new DistinctFunc("customerKey");
                countFunc.setNestedFunc(distinctFunc);
                nUVCountCQDay.setFunc(countFunc);
                nUVCountCQDay.setInterval("1d,-8h");
                nUVCountCQDay.setQueryCondition(new QueryCondition("newStatus", SqlCondition.eq, "n_uv"));
                dbClient.createCQ(nUVCountCQDay);
            }
            // 老用户
            String oUVCountCQ = "cq_ouv_count";
            if (!dbClient.existCQ(oUVCountCQ)) {
                ContinuousQuery oUVCountCQDay = new ContinuousQuery();
                oUVCountCQDay.setName(oUVCountCQ);
                oUVCountCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                oUVCountCQDay.setInto(baseDay);
                CountFunc countFunc = new CountFunc(null, "ouv_count");
                DistinctFunc distinctFunc = new DistinctFunc("customerKey");
                countFunc.setNestedFunc(distinctFunc);
                oUVCountCQDay.setFunc(countFunc);
                oUVCountCQDay.setInterval("1d,-8h");
                oUVCountCQDay.setQueryCondition(new QueryCondition("newStatus", SqlCondition.eq, "o_uv"));
                dbClient.createCQ(oUVCountCQDay);
            }
            // IP TOP数据
            String ipTopCQ = "cq_ip_province_top";
            if (!dbClient.existCQ(ipTopCQ)) {
                ContinuousQuery ipTopCQDay = new ContinuousQuery();
                ipTopCQDay.setName(ipTopCQ);
                ipTopCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                ipTopCQDay.setInto(Constants.cq_prefix.concat("ip_province_top").concat(Constants.day));
                CountFunc countFunc = new CountFunc("customerKey", "province_count");
                ipTopCQDay.setFunc(countFunc);
                ipTopCQDay.setInterval("1d,-8h");
                ipTopCQDay.setGroupkey("province");
                ipTopCQDay.setQueryCondition(new QueryCondition("type", SqlCondition.eq, "UV"));
                dbClient.createCQ(ipTopCQDay);
            }
            // compeleteUrl TOP 数据
            String urlTopCQ = "cq_url_top";
            if (!dbClient.existCQ(urlTopCQ)) {
                ContinuousQuery urlTopCQDay = new ContinuousQuery();
                urlTopCQDay.setName(urlTopCQ);
                urlTopCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                urlTopCQDay.setInto(Constants.cq_prefix.concat("url_top").concat(Constants.day));
                CountFunc countFunc = new CountFunc("customerKey", "compeleteUrl_count");
                urlTopCQDay.setFunc(countFunc);
                urlTopCQDay.setInterval("1d,-8h");
                urlTopCQDay.setGroupkey("compeleteUrl");
                urlTopCQDay.setQueryCondition(new QueryCondition("type", SqlCondition.eq, "PV"));
                dbClient.createCQ(urlTopCQDay);
            }
            // projectVersion TOP 数据
            String projectVersionTopCQ = "cq_project_version_top";
            if (!dbClient.existCQ(projectVersionTopCQ)) {
                ContinuousQuery projectVersionTopCQDay = new ContinuousQuery();
                projectVersionTopCQDay.setName(projectVersionTopCQ);
                // 源tab
                projectVersionTopCQDay.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                // 目标表tab
                projectVersionTopCQDay.setInto(Constants.cq_prefix.concat("project_version_top").concat(Constants.day));
                // 统计相同应用版本的用户数，并起别名为projectVersion_count
                CountFunc countFunc = new CountFunc("customerKey", "projectVersion_count");
                projectVersionTopCQDay.setFunc(countFunc);
                // 后一参数为offset_interval，表示向前或向后移动InfluxDB数据库的预设时间边界。offset_interval可以为正或负
                projectVersionTopCQDay.setInterval("1d,-8h");
                // 按照应用版本分组
                projectVersionTopCQDay.setGroupkey("projectVersion");
                projectVersionTopCQDay.setQueryCondition(new QueryCondition("type", SqlCondition.eq, "UV"));
                dbClient.createCQ(projectVersionTopCQDay);
            }
        } else if (agentType == FrontAgentType.API_INVOKE) {
            // API 总调用
            String apiIvkCountCQ = "cq_apiInvoke_count";
            if (!dbClient.existCQ(apiIvkCountCQ)) {
                ContinuousQuery apiIvkCQHour = new ContinuousQuery();
                apiIvkCQHour.setName(apiIvkCountCQ);
                apiIvkCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                apiIvkCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc("customerKey", "api_invoke_count");
                apiIvkCQHour.setFunc(countFunc);
                apiIvkCQHour.setInterval(interval);
                dbClient.createCQ(apiIvkCQHour);
            }
            // API 调用成功
            String apiIvkSuccCountCQ = "cq_apiInvoke_succCount";
            if (!dbClient.existCQ(apiIvkSuccCountCQ)) {
                ContinuousQuery apiIvkSuccCQHour = new ContinuousQuery();
                apiIvkSuccCQHour.setName(apiIvkSuccCountCQ);
                apiIvkSuccCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                apiIvkSuccCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc("customerKey", "api_invoke_succ");
                apiIvkSuccCQHour.setFunc(countFunc);
                apiIvkSuccCQHour.setInterval(interval);
                apiIvkSuccCQHour.setQueryCondition(new QueryCondition("statusText", SqlCondition.eq, "OK"));
                dbClient.createCQ(apiIvkSuccCQHour);
            }
            // API 调用失败
            String apiIvkFailCountCQ = "cq_apiInvoke_failCount";
            if (!dbClient.existCQ(apiIvkFailCountCQ)) {
                ContinuousQuery apiIvkFailCQHour = new ContinuousQuery();
                apiIvkFailCQHour.setName(apiIvkFailCountCQ);
                apiIvkFailCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                apiIvkFailCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc("customerKey", "api_invoke_fail");
                apiIvkFailCQHour.setFunc(countFunc);
                apiIvkFailCQHour.setInterval(interval);
                apiIvkFailCQHour.setQueryCondition(new QueryCondition("statusText", SqlCondition.ne, "OK"));
                dbClient.createCQ(apiIvkFailCQHour);
            }

            // API 平均耗时
            String apiLoadTimeMeanCQ = "cq_apiLoadTime_mean";
            if (!dbClient.existCQ(apiLoadTimeMeanCQ)) {
                ContinuousQuery apiLoadTimeMeanCQHour = new ContinuousQuery();
                apiLoadTimeMeanCQHour.setName(apiLoadTimeMeanCQ);
                apiLoadTimeMeanCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                apiLoadTimeMeanCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("loadTime", "api_load_time_mean");
                apiLoadTimeMeanCQHour.setFunc(meanFunc);
                apiLoadTimeMeanCQHour.setInterval(interval);
                dbClient.createCQ(apiLoadTimeMeanCQHour);
            }

            //API 平均耗时TOP
            String apiLoadTimeMeanTopCQ = "cq_api_load_mean_top";
            if (!dbClient.existCQ(apiLoadTimeMeanTopCQ)) {
                ContinuousQuery apiLoadTimeMeanTop = new ContinuousQuery();
                apiLoadTimeMeanTop.setName(apiLoadTimeMeanTopCQ);
                apiLoadTimeMeanTop.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                apiLoadTimeMeanTop.setInto(baseDay);
                MeanFunc meanFunc = new MeanFunc("loadTime", "load_mean");
                apiLoadTimeMeanTop.setFunc(meanFunc);
                apiLoadTimeMeanTop.setInterval("1d,-8h");
                apiLoadTimeMeanTop.setGroupkey("httpUrl");
                dbClient.createCQ(apiLoadTimeMeanTop);
            }
        } else if (agentType == FrontAgentType.JS_ERROR) {
            // JS 报错
            String jsErrorCountCQ = "cq_jsError_count";
            if (!dbClient.existCQ(jsErrorCountCQ)) {
                ContinuousQuery jsErrorCQHour = new ContinuousQuery();
                jsErrorCQHour.setName(jsErrorCountCQ);
                jsErrorCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                jsErrorCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc("customerKey", "js_error_count");
                jsErrorCQHour.setFunc(countFunc);
                jsErrorCQHour.setInterval(interval);
                dbClient.createCQ(jsErrorCQHour);
            }
        } else if (agentType == FrontAgentType.PAGE_LOADER) {
            // 页面加载 平均耗时
            String pageLoadMeanCQ = "cq_pageLoad_mean";
            if (!dbClient.existCQ(pageLoadMeanCQ)) {
                ContinuousQuery pageLoadMeanCQHour = new ContinuousQuery();
                pageLoadMeanCQHour.setName(pageLoadMeanCQ);
                pageLoadMeanCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageLoadMeanCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("load", "page_load_mean");
                pageLoadMeanCQHour.setFunc(meanFunc);
                pageLoadMeanCQHour.setInterval(interval);
                dbClient.createCQ(pageLoadMeanCQHour);
            }

            // DOM 加载耗时
            String pageDomMeanCQ = "cq_pageDom_mean";
            if (!dbClient.existCQ(pageDomMeanCQ)) {
                ContinuousQuery pageDomMeanCQHour = new ContinuousQuery();
                pageDomMeanCQHour.setName(pageDomMeanCQ);
                pageDomMeanCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageDomMeanCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("dom", "page_dom_mean");
                pageDomMeanCQHour.setFunc(meanFunc);
                pageDomMeanCQHour.setInterval(interval);
                dbClient.createCQ(pageDomMeanCQHour);
            }

            // TTFB 平均耗时
            String pageTtfbMeanCQ = "cq_pageTtfb_mean";
            if (!dbClient.existCQ(pageTtfbMeanCQ)) {
                ContinuousQuery pageTtfbMeanCQHour = new ContinuousQuery();
                pageTtfbMeanCQHour.setName(pageTtfbMeanCQ);
                pageTtfbMeanCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageTtfbMeanCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("ttfb", "page_ttfb_mean");
                pageTtfbMeanCQHour.setFunc(meanFunc);
                pageTtfbMeanCQHour.setInterval(interval);
                dbClient.createCQ(pageTtfbMeanCQHour);
            }

            // DNS 解析耗时
            String pageDNSMeanCQ = "cq_pageDNS_mean";
            if (!dbClient.existCQ(pageDNSMeanCQ)) {
                ContinuousQuery pageDNSCQHour = new ContinuousQuery();
                pageDNSCQHour.setName(pageDNSMeanCQ);
                pageDNSCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageDNSCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("dns", "page_dns_mean");
                pageDNSCQHour.setFunc(meanFunc);
                pageDNSCQHour.setInterval(interval);
                dbClient.createCQ(pageDNSCQHour);
            }

            // TCP 连接耗时
            String pageTCPMeanCQ = "cq_pageTCP_mean";
            if (!dbClient.existCQ(pageTCPMeanCQ)) {
                ContinuousQuery pageTCPCQHour = new ContinuousQuery();
                pageTCPCQHour.setName(pageTCPMeanCQ);
                pageTCPCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageTCPCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("tcp", "page_tcp_mean");
                pageTCPCQHour.setFunc(meanFunc);
                pageTCPCQHour.setInterval(interval);
                dbClient.createCQ(pageTCPCQHour);
            }

            // fpt 首次渲染耗时
            String pageFptMeanCQ = "cq_pageFpt_mean";
            if (!dbClient.existCQ(pageFptMeanCQ)) {
                ContinuousQuery pageFptCQHour = new ContinuousQuery();
                pageFptCQHour.setName(pageFptMeanCQ);
                pageFptCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageFptCQHour.setInto(baseHour);
                MeanFunc meanFunc = new MeanFunc("fpt", "page_fpt_mean");
                pageFptCQHour.setFunc(meanFunc);
                pageFptCQHour.setInterval(interval);
                dbClient.createCQ(pageFptCQHour);
            }

            // 页面平均耗时TOP
            String pageLoadMeanTopCQ = "cq_page_load_mean_top";
            if (!dbClient.existCQ(pageLoadMeanTopCQ)) {
                ContinuousQuery pageLoadMeanTop = new ContinuousQuery();
                pageLoadMeanTop.setName(pageLoadMeanTopCQ);
                pageLoadMeanTop.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pageLoadMeanTop.setInto(baseDay);
                MeanFunc meanFunc = new MeanFunc("load", "page_load_mean");
                pageLoadMeanTop.setFunc(meanFunc);
                pageLoadMeanTop.setInterval("1d,-8h");
                pageLoadMeanTop.setGroupkey("compeleteUrl");
                dbClient.createCQ(pageLoadMeanTop);
            }
        } else if (agentType == FrontAgentType.LOADER_RESOURCE) {
            // 静态资源错误量
            String rsErrorCountCQ = "cq_rs_error_count";
            if (!dbClient.existCQ(rsErrorCountCQ)) {
                ContinuousQuery pvCQHour = new ContinuousQuery();
                pvCQHour.setName(rsErrorCountCQ);
                pvCQHour.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                pvCQHour.setInto(baseHour);
                CountFunc countFunc = new CountFunc("customerKey", "rs_error_count");
                pvCQHour.setFunc(countFunc);
                pvCQHour.setInterval(interval);
                dbClient.createCQ(pvCQHour);
            }
        } else if (agentType == FrontAgentType.CUSTOM_EVENT) {
            // 自定义事件描述设置
            String eventDescCQ = "cq_customEvent_desc";
            if (!dbClient.existCQ(eventDescCQ)) {
                ContinuousQuery eventDesc = new ContinuousQuery();
                eventDesc.setName(eventDescCQ);
                eventDesc.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                eventDesc.setInto(Constants.cq_prefix.concat("custom_event").concat(Constants.day));
                FirstFunc descFunc = new FirstFunc("eventDesc", "eventDesc");
                eventDesc.setFunc(descFunc);
                eventDesc.setInterval("1d,-8h");
                eventDesc.setGroupkey("eventType");
                dbClient.createCQ(eventDesc);
            }

            // 自定义事件PV次数统计
            String cePVCQ = "cq_customEvent_pv";
            if (!dbClient.existCQ(cePVCQ)) {
                ContinuousQuery cePVCount = new ContinuousQuery();
                cePVCount.setName(cePVCQ);
                cePVCount.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                cePVCount.setInto(Constants.cq_prefix.concat("custom_event").concat(Constants.day));
                CountFunc countFunc = new CountFunc("eventDesc", "pv");
                cePVCount.setFunc(countFunc);
                cePVCount.setInterval("1d,-8h");
                cePVCount.setGroupkey("eventType");
                dbClient.createCQ(cePVCount);
            }

            // 自定义事件UV次数统计
            String ceUVCQ = "cq_customEvent_uv";
            if (!dbClient.existCQ(ceUVCQ)) {
                ContinuousQuery ceUVCount = new ContinuousQuery();
                ceUVCount.setName(ceUVCQ);
                ceUVCount.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                ceUVCount.setInto(Constants.cq_prefix.concat("custom_event").concat(Constants.day));
                CountFunc uvFunc = new CountFunc("null",  "uv");
                uvFunc.setNestedFunc(new DistinctFunc("customerKey"));
                ceUVCount.setFunc(uvFunc);
                ceUVCount.setInterval("1d,-8h");
                ceUVCount.setGroupkey("eventType");
                dbClient.createCQ(ceUVCount);
            }

            // 自定义事件PUV次数统计
            String cePUVCQ = "cq_customEvent_puv";
            if (!dbClient.existCQ(cePUVCQ)) {
                ContinuousQuery cePUVCount = new ContinuousQuery();
                cePUVCount.setName(cePUVCQ);
                cePUVCount.setSource(Constants.front_prefix.concat(agentType.name().toLowerCase()));
                cePUVCount.setInto(Constants.cq_prefix.concat("custom_event").concat(Constants.day));
                CountFunc puvFunc = new CountFunc("null",  "puv");
                puvFunc.setNestedFunc(new DistinctFunc("pid"));
                cePUVCount.setFunc(puvFunc);
                cePUVCount.setInterval("1d,-8h");
                cePUVCount.setGroupkey("eventType");
                dbClient.createCQ(cePUVCount);
            }
        }
    }
}
