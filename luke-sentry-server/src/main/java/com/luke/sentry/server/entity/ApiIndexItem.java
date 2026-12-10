package com.luke.sentry.server.entity;


import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.enums.GcTypeEnum;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 后端API接口统计指标项
 */
public enum ApiIndexItem {

    REQ_COUNT("总请求量") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.api_prefix.concat(apiKey);
            QueryFunc queryFunc = new CountFunc("apiNote", "val");
            return builder.func(tabName, baseCondition, queryFunc);
        }
    },
    SUCC_COUNT("成功量") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.api_prefix.concat(apiKey);
            QueryFunc queryFunc = new CountFunc("apiNote", "val");
            QueryCondition queryCondition = new QueryCondition("successed", SqlCondition.eq, "true");
            queryCondition.and(baseCondition);
            return builder.func(tabName, queryCondition, queryFunc);
        }
    },
    FAIL_COUNT("失败量") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.api_prefix.concat(apiKey);
            QueryFunc queryFunc = new CountFunc("apiNote", "val");
            QueryCondition queryCondition = new QueryCondition("successed", SqlCondition.eq, "false");
            queryCondition.and(baseCondition);
            return builder.func(tabName, queryCondition, queryFunc);
        }
    },
    ELPTIME_MEAN("平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.api_prefix.concat(apiKey);
            QueryFunc queryFunc = new MeanFunc("elpasedTime", "val");
            return builder.func(tabName, baseCondition, queryFunc);
        }

        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat(apiKey).concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "val");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    ALT_COUNT("告警数量") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            return oldDataQuery(builder, apiKey, baseCondition);
        }
    },
    SUCC_RATE("成功率") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            List<Map<String, Object>> requestCountMap = REQ_COUNT.realTimeQuery(builder, apiKey, baseCondition);
            if (requestCountMap != null && !requestCountMap.isEmpty()) {
                List<Map<String, Object>> succCountMap = SUCC_COUNT.realTimeQuery(builder, apiKey, baseCondition);
                for (int i = 0; i < requestCountMap.size(); i++) {
                    BigDecimal reqCount = new BigDecimal(String.valueOf(requestCountMap.get(i).getOrDefault("val", "0")));
                    BigDecimal succCount = new BigDecimal(succCountMap == null || succCountMap.isEmpty() ? "0" : String.valueOf(succCountMap.get(i).getOrDefault("val", "0")));
                    if (BigDecimal.ZERO.compareTo(reqCount) < 0) {
                        if (BigDecimal.ZERO.compareTo(succCount) < 0) {
                            String succRate = succCount.divide(reqCount,2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                            requestCountMap.get(i).put("val", succRate);
                        } else {
                            requestCountMap.get(i).put("val", "0");
                        }
                    } else {
                        requestCountMap.get(i).put("val", "100");
                    }
                }
            }
            return requestCountMap;
        }

        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            List<Map<String, Object>> requestCountMap = REQ_COUNT.oldDataQuery(builder, apiKey, baseCondition);
            if (requestCountMap != null && !requestCountMap.isEmpty()) {
                List<Map<String, Object>> succCountMap = SUCC_COUNT.oldDataQuery(builder, apiKey, baseCondition);
                for (int i = 0; i < requestCountMap.size(); i++) {
                    BigDecimal reqCount = new BigDecimal(String.valueOf(requestCountMap.get(i).getOrDefault("val", "0")));
                    BigDecimal succCount = new BigDecimal(succCountMap == null || succCountMap.isEmpty() ? "0" : String.valueOf(succCountMap.get(i).getOrDefault("val", "0")));
                    if (BigDecimal.ZERO.compareTo(reqCount) < 0 && BigDecimal.ZERO.compareTo(succCount) < 0) {
                        String succRate = succCount.divide(reqCount,2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        requestCountMap.get(i).put("val", succRate);
                    } else {
                        requestCountMap.get(i).put("val", "0");
                    }
                }
            }
            return requestCountMap;
        }
    },

    JVM_RATE("堆内存使用率") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.jvm_prefix.concat(apiKey);
            QueryFunc queryFunc1 = new NoneFunc("appName", "appName");
            QueryFunc queryFunc2 = new NoneFunc("instanceName", "instanceName");
            QueryFunc queryFunc3 = new NoneFunc("maxHeapMemory", "maxHeapMemory");
            QueryFunc queryFunc = new MaxFunc("usedHeapMemory", "usedHeapMemory");
            return builder.func(tabName, baseCondition, queryFunc1,queryFunc2,queryFunc3,queryFunc);
        }
    },

    CPU_RATE("CPU使用率") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            String tabName = Constants.jvm_prefix.concat(apiKey);
            QueryFunc queryFunc1 = new NoneFunc("appName", "appName");
            QueryFunc queryFunc2 = new NoneFunc("instanceName", "instanceName");
            QueryFunc queryFunc = new MaxFunc("cpuUsage", "cpuUsage");
            return builder.func(tabName, baseCondition, queryFunc1,queryFunc2,queryFunc);
        }
    },

    GC_RATE("FULL GC频率监控") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
            // 从 JVM 表（[jvm]jvm.{appName}.collect）中统计 Full GC 次数
            // ogcCount 字段是每个采集周期内 old/full GC 的增量次数，这里做时间窗口内的汇总
            // apiKey 是 appName（如 "saas-admin"），需要构建为 "jvm.{appName}.collect" 格式
            String tabName = Constants.jvm_prefix.concat("jvm.").concat(apiKey).concat(".collect");
            QueryFunc queryFunc = new SumFunc("ogcCount", "fullGcCount");
            return builder.func(tabName, baseCondition, queryFunc);
        }
    },

    ;
    private String describe;

    ApiIndexItem(String describe) {
        this.describe = describe;
    }

    public abstract List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition);

    public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, String apiKey, QueryCondition baseCondition) {
        String tabStr = Constants.cq_prefix.concat(apiKey).concat(Constants.hour);
        QueryFunc queryFunc = new SumFunc(this.name().toLowerCase(), "val");
        return builder.func(tabStr, baseCondition, queryFunc);
    }
}
