package com.luke.sentry.server.entity.front;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.Constants;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;

/**
 * 前端统计指标
 */
public enum FrontIndexItem {

    PV_COUNT("PV请求总量") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "PV");
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, queryCondition, countKey);
        }

    },
    UV_COUNT("UV请求总量"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, queryCondition, countKey);
        }
    },
    API_INVOKE_COUNT("接口请求总量"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, baseCondition, countKey);
        }
    },
    API_INVOKE_SUCC_RATE("接口请求成功率"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            List<Map<String, Object>> mapList = API_INVOKE_COUNT.realTimeQuery(builder, baseCondition);
            if (mapList != null && !mapList.isEmpty()) {
                QueryCondition queryCondition = new QueryCondition("statusText", SqlCondition.eq, "OK");
                queryCondition.and(baseCondition);
                String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
                CountFunc countKey = new CountFunc("customerKey", "count");
                List<Map<String, Object>> succList = builder.func(tabStr, queryCondition, countKey);
                for (int i = 0; i < mapList.size(); i++) {
                    BigDecimal count = new BigDecimal(String.valueOf(mapList.get(i).getOrDefault("count", "0")));
                    if (BigDecimal.ZERO.compareTo(count) < 0) {
                        BigDecimal succCount = succList.size() > i ? new BigDecimal(String.valueOf(succList.get(i).getOrDefault("count", "0"))) : BigDecimal.ZERO;
                        String succRate = succCount.divide(count, 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        mapList.get(i).put("count", succRate);
                    }
                }

            }
            return mapList;
        }

        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            List<Map<String, Object>> mapList = API_INVOKE_COUNT.oldDataQuery(builder, baseCondition);
            if (mapList != null && !mapList.isEmpty()) {
                String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
                QueryFunc queryFunc = new SumFunc("api_invoke_succ", "count");
                List<Map<String, Object>> succList = builder.func(tabStr, baseCondition, queryFunc);
                for (int i = 0; i < mapList.size(); i++) {
                    BigDecimal count = new BigDecimal(String.valueOf(mapList.get(i).getOrDefault("count", "0")));
                    if (BigDecimal.ZERO.compareTo(count) < 0) {
                        BigDecimal succCount = succList.size() > i ? new BigDecimal(String.valueOf(succList.get(i).getOrDefault("count", "0"))) : BigDecimal.ZERO;
                        String succRate = succCount.divide(count, 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        mapList.get(i).put("count", succRate);
                    }
                }

            }
            return mapList;
        }
    },
    API_INVOKE_FAIL("接口请求报错量"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            QueryCondition queryCondition = new QueryCondition("statusText", SqlCondition.ne, "OK");
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, queryCondition, countKey);
        }
    },
    API_LOAD_TIME_MEAN("接口平均耗时"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("loadTime", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }

        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    JS_ERROR_COUNT("JS错误量"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.JS_ERROR.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, baseCondition, countKey);
        }
    },
    JS_ERROR_RATE("JS错误率"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            CountFunc distanceCountKey = new CountFunc(null, "count");
            distanceCountKey.setNestedFunc(new DistinctFunc("customerKey"));
            String jsErrorTabStr = Constants.front_prefix.concat(FrontAgentType.JS_ERROR.name().toLowerCase());
            List<Map<String, Object>> disCountResult = builder.func(jsErrorTabStr, baseCondition, distanceCountKey);
            if (disCountResult != null && !disCountResult.isEmpty()) {
                List<Map<String, Object>> uvMapList = UV_COUNT.realTimeQuery(builder, baseCondition);
                for (int i = 0; i < disCountResult.size(); i++) {
                    BigDecimal jsCount = new BigDecimal(String.valueOf(disCountResult.get(i).getOrDefault("count", "0")));
                    if (BigDecimal.ZERO.compareTo(jsCount) < 0) {
                        BigDecimal uvCount = new BigDecimal(String.valueOf(uvMapList.get(i).getOrDefault("count", "0")));
                        String succRate = jsCount.divide(uvCount,2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        disCountResult.get(i).put("count", succRate);
                    }

                }
            }
            return disCountResult;
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            List<Map<String, Object>> jsMapList = JS_ERROR_COUNT.oldDataQuery(builder, baseCondition);
            if (jsMapList != null && !jsMapList.isEmpty()) {
                List<Map<String, Object>> uvMapList = UV_COUNT.oldDataQuery(builder, baseCondition);
                for (int i = 0; i < jsMapList.size(); i++) {
                    BigDecimal jsCount = new BigDecimal(String.valueOf(jsMapList.get(i).getOrDefault("count", "0")));
                    if (BigDecimal.ZERO.compareTo(jsCount) < 0) {
                        BigDecimal uvCount = new BigDecimal(String.valueOf(uvMapList.get(i).getOrDefault("count", "0")));
                        String jsErrorRate = jsCount.divide(uvCount, 2, RoundingMode.CEILING).multiply(BigDecimal.valueOf(100)).toPlainString();
                        jsMapList.get(i).put("count", jsErrorRate);
                    } else {

                    }
                }
            }
            return jsMapList;
        }
    },
    RS_ERROR_COUNT("静态资源错误量"){
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.LOADER_RESOURCE.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, baseCondition, countKey);
        }
    },
    PAGE_LOAD_MEAN("页面加载平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("load", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    PAGE_DOM_MEAN("页面DOM加载平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("dom", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    PAGE_TTFB_MEAN("ttfb加载平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("ttfb", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    PAGE_DNS_MEAN("DNS平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("dns", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    PAGE_TCP_MEAN("tcp连接平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("tcp", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    PAGE_FPT_MEAN("首次渲染平均耗时") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            MeanFunc queryFunc = new MeanFunc("fpt", "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    IP_COUNT("IP数") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc ipCountFunc = new CountFunc(null, "count");
            DistinctFunc distinctFunc = new DistinctFunc("monitorIp");
            ipCountFunc.setNestedFunc(distinctFunc);
            return builder.func(tabStr, baseCondition, ipCountFunc);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("ip_top").concat(Constants.day);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    FREQUENCY_COUNT("频次(uv/pv)") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            List<Map<String, Object>> uvCountMap = UV_COUNT.realTimeQuery(builder, baseCondition);
            List<Map<String, Object>> pvCountMap = PV_COUNT.realTimeQuery(builder, baseCondition);
            for (int i = 0; i < uvCountMap.size(); i++) {
                BigDecimal uvCount = new BigDecimal(String.valueOf(uvCountMap.get(i).getOrDefault("count", "0")));
                BigDecimal pvCount = new BigDecimal(String.valueOf(pvCountMap.get(i).getOrDefault("count", "0")));
                if (BigDecimal.ZERO.compareTo(uvCount) < 0 && BigDecimal.ZERO.compareTo(pvCount) < 0) {
                    String frequency = pvCount.divide(uvCount, 2, RoundingMode.CEILING).toPlainString();
                    uvCountMap.get(i).put("count", frequency);
                }
            }
            return uvCountMap;
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            List<Map<String, Object>> uvCountMap = UV_COUNT.oldDataQuery(builder, baseCondition);
            List<Map<String, Object>> pvCountMap = PV_COUNT.oldDataQuery(builder, baseCondition);
            for (int i = 0; i < uvCountMap.size(); i++) {
                BigDecimal uvCount = new BigDecimal(String.valueOf(uvCountMap.get(i).getOrDefault("count", "0")));
                BigDecimal pvCount = new BigDecimal(pvCountMap == null || pvCountMap.isEmpty() ? "0" : String.valueOf(pvCountMap.get(i).getOrDefault("count", "0")));
                if (BigDecimal.ZERO.compareTo(uvCount) < 0 && BigDecimal.ZERO.compareTo(pvCount) < 0) {
                    String frequency = pvCount.divide(uvCount,2, RoundingMode.CEILING).toPlainString();
                    uvCountMap.get(i).put("count", frequency);
                } else {
                    uvCountMap.get(i).put("count", "0");
                }
            }
            return uvCountMap;
        }
    },
    NUV_COUNT("新用户") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            QueryCondition queryCondition = new QueryCondition("newStatus", SqlCondition.eq, "n_uv");
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, queryCondition, countKey);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.day);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    },
    OUV_COUNT("老用户") {
        @Override
        public List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            QueryCondition queryCondition = new QueryCondition("newStatus", SqlCondition.eq, "o_uv");
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            return builder.func(tabStr, queryCondition, countKey);
        }
        @Override
        public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.day);
            QueryFunc queryFunc = new MeanFunc(this.name().toLowerCase(), "count");
            return builder.func(tabStr, baseCondition, queryFunc);
        }
    }
    ;

    private String describe;

    FrontIndexItem(String describe) {
        this.describe = describe;
    }

    public abstract List<Map<String, Object>> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition);

    public List<Map<String, Object>> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition) {
        String tabStr = Constants.cq_prefix.concat("base").concat(Constants.hour);
        QueryFunc queryFunc = new SumFunc(this.name().toLowerCase(), "count");
        return builder.func(tabStr, baseCondition, queryFunc);
    }

}
