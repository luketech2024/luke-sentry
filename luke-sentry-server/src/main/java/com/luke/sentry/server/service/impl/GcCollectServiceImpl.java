package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.server.entity.EndPointEnum;
import com.luke.sentry.server.entity.GcLogEntity;
import com.luke.sentry.server.entity.UserIdInfo;
import com.luke.sentry.server.service.CollectService;
import com.luke.sentry.server.service.common.EndPointService;
import com.luke.sentry.storage.handle.query.ComplexContinuousQuery;
import com.luke.sentry.storage.handle.query.MaxFunc;
import com.luke.sentry.storage.handle.query.MeanFunc;
import com.luke.sentry.storage.handle.query.QueryFunc;
import com.luke.sentry.storage.repository.InfluxTemplate;
import com.luke.sentry.storage.repository.InfluxTemplateFactory;
import io.netty.util.concurrent.DefaultThreadFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
@Slf4j
public class GcCollectServiceImpl implements CollectService<GcLogEntity> {

    @Autowired
    private InfluxTemplateFactory influxTemplateFactory;

    @Autowired
    private EndPointService endPointService;

    @Override
    public void submit(GcLogEntity entity) {
        batchSubmit(Arrays.asList(entity));
    }

    private ThreadPoolExecutor executor;

    @PostConstruct
    public void init() {
        int coreThread = Runtime.getRuntime().availableProcessors() + 1;
        executor = new ThreadPoolExecutor(coreThread, coreThread,
                0L, TimeUnit.MILLISECONDS,
                new LinkedBlockingQueue<>(), new DefaultThreadFactory("gc-influxdb-write", false));
    }

    @Override
    public void batchSubmit(List<GcLogEntity> entityList) {
        Map<String, List<GcLogEntity>> appGroup = entityList.stream().collect(Collectors.groupingBy(k -> k.getAppName()));
//        log.info("appGroup:{}", JSON.toJSONString(appGroup));
        appGroup.entrySet().forEach(app -> {
            executor.submit(() -> {
//                log.info("app:{}",app);
                InfluxTemplate influxTemplate = influxTemplateFactory.getInfluxTemplate(app.getValue().get(0).getProjectKey());
                String dbName = endPointService.getDatabaseName(EndPointEnum.BACK, app.getKey());
                InfluxTemplate.Builder dbClient = influxTemplate.influxBuild(dbName).createDBIfNotExists("48h");
                dbClient.batchInsert(app.getValue());
//                Set<String> apiSet = app.getValue().stream().map(m -> m.getAppName()).collect(Collectors.toSet());
//                apiSet.parallelStream().forEach(api -> genCQ(dbClient, api));
            });
        });
    }


    /**
     * 生产CQ
     */
    public void genCQ(InfluxTemplate.Builder dbClient, String apiKey) {

        String jvmMinute = Constants.cq_prefix.concat(apiKey).concat(Constants.minute).concat("_2m");

        //jvm平均值
        String jvmMeanCQ = String.format("cq_%s_jvmMean_2m", apiKey);

        //删除连续查询
//        boolean value = dbClient.deleteCQ(jvmMeanCQ);
//        log.info("value:{}",value);

//        boolean delete = dbClient.delete(jvmMinute, null);
//        log.info("value:{} delete:{}",value,delete);


        if (!dbClient.existCQ(jvmMeanCQ)) {
            ComplexContinuousQuery reqCQMinute = new ComplexContinuousQuery();
            reqCQMinute.setName(jvmMeanCQ);
            reqCQMinute.setSource(Constants.jvm_prefix.concat("jvm.").concat(apiKey).concat(".collect"));
            reqCQMinute.setInto(jvmMinute);

//            QueryFunc queryFunc1 = new NoneFunc("appName", null);
//            QueryFunc queryFunc2 = new NoneFunc("instanceName", "instanceName");
//            QueryFunc queryFunc3 = new NoneFunc("maxHeapMemory", "maxHeapMemory");
//            QueryFunc queryFunc4 = new NoneFunc("maxNonHeapMemory", "maxNonHeapMemory");
            MeanFunc meanFunc1 = new MeanFunc("usedHeapMemory", "usedHeapMemory_mean");
            MeanFunc meanFunc2 = new MeanFunc("usedNonHeapMemory", "usedNonHeapMemory_mean");
            QueryFunc maxFunc1 = new MaxFunc("maxHeapMemory", "maxHeapMemory");
            QueryFunc maxFunc2 = new MaxFunc("maxNonHeapMemory", "maxNonHeapMemory");

            QueryFunc[] funcs = {meanFunc1,meanFunc2,maxFunc1,maxFunc2};
            reqCQMinute.setFuncs(funcs);

            reqCQMinute.setGroupkey("instanceName");
            reqCQMinute.setInterval("1m");
            dbClient.createCQ(reqCQMinute);
        }

    }

    @Override
    public boolean userSupple(UserIdInfo userIdInfo) {
        return false;
    }
}
