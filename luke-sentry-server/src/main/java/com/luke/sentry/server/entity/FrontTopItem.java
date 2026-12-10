package com.luke.sentry.server.entity;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.server.entity.front.FrontAgentType;
import com.luke.sentry.storage.handle.query.*;
import com.luke.sentry.storage.repository.InfluxTemplate;
import java.math.BigDecimal;
import java.util.*;
import org.apache.commons.lang3.StringUtils;
import org.influxdb.dto.QueryResult;

public enum FrontTopItem {
    URL_TOP("网站访问量Top", "compeleteUrl") {
        public List<TopEntity> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "PV");
            if (StringUtils.isNotBlank(baseCondition.getGroupKey())) {
                queryCondition.group(baseCondition.getGroupKey() + "," + this.getTagKey());
                baseCondition.setGroupKey(null);
            } else {
                queryCondition.group(this.getTagKey());
            }
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            QueryResult queryResult = builder.group(tabStr, queryCondition, countKey);
            return handle(queryResult, topNum);
        }
    },
    IP_PROVINCE_TOP("IP省份Top", "province"),
    PAGE_LOAD_MEAN_TOP("页面加载耗时Top", "compeleteUrl") {
        public List<TopEntity> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            if (StringUtils.isNotBlank(baseCondition.getGroupKey())) {
                baseCondition.group(baseCondition.getGroupKey() + "," + this.getTagKey());
            } else {
                baseCondition.group(this.getTagKey());
            }
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PAGE_LOADER.name().toLowerCase());
            QueryFunc meanKey = new MeanFunc("load", "count");
            QueryResult queryResult = builder.group(tabStr, baseCondition, meanKey);
            return handle(queryResult, topNum);
        }

        public List<TopEntity> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            List<TopEntity> result = new ArrayList<>();
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.day);
            QueryFunc queryFunc = new TopFunc("page_load_mean", "val", topNum);
            NoneFunc noneFunc = new NoneFunc(this.getTagKey());
            List<Map<String, Object>> queryResult = builder.func(tabStr, baseCondition, queryFunc, noneFunc);
            if (queryResult != null) {
                for (int i = 0; i < queryResult.size(); i++) {
                    Map<String, Object> funcVal = queryResult.get(i);
                    String key = String.valueOf(funcVal.get(this.getTagKey()));
                    result.add(new TopEntity(key, new BigDecimal(String.valueOf(funcVal.get("val")))));
                }
            }
            return result;
        }
    },
    API_LOAD_MEAN_TOP("API加载耗时Top", "httpUrl") {
        public List<TopEntity> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            if (StringUtils.isNotBlank(baseCondition.getGroupKey())) {
                baseCondition.group(baseCondition.getGroupKey() + "," + this.getTagKey());
            } else {
                baseCondition.group(this.getTagKey());
            }
            String tabStr = Constants.front_prefix.concat(FrontAgentType.API_INVOKE.name().toLowerCase());
            QueryFunc meanKey = new MeanFunc("loadTime", "count");
            QueryResult queryResult = builder.group(tabStr, baseCondition, meanKey);
            return handle(queryResult, topNum);
        }

        public List<TopEntity> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            List<TopEntity> result = new ArrayList<>();
            String tabStr = Constants.cq_prefix.concat("base").concat(Constants.day);
            QueryFunc queryFunc = new TopFunc("load_mean", "val", topNum);
            NoneFunc noneFunc = new NoneFunc(this.getTagKey());
            List<Map<String, Object>> queryResult = builder.func(tabStr, baseCondition, queryFunc, noneFunc);
            if (queryResult != null) {
                for (int i = 0; i < queryResult.size(); i++) {
                    Map<String, Object> funcVal = queryResult.get(i);
                    String key = String.valueOf(funcVal.get(this.getTagKey()));
                    result.add(new TopEntity(key, new BigDecimal(String.valueOf(funcVal.get("val")))));
                }
            }
            return result;
        }
    },
    PROJECT_VERSION_TOP("应用版本Top", "projectVersion") {
        public List<TopEntity> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
            if (StringUtils.isNotBlank(baseCondition.getGroupKey())) {
                queryCondition.group(baseCondition.getGroupKey() + "," + this.getTagKey());
                baseCondition.setGroupKey(null);
            } else {
                queryCondition.group(this.getTagKey());
            }
            queryCondition.and(baseCondition);
            String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
            CountFunc countKey = new CountFunc("customerKey", "count");
            QueryResult queryResult = builder.group(tabStr, queryCondition, countKey);
            return handle(queryResult, topNum);
        }

        public List<TopEntity> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
            List<TopEntity> result = new ArrayList<>();
            String tabStr = Constants.cq_prefix.concat("project_version_top").concat(Constants.day);
            QueryFunc queryFunc = new TopFunc("projectVersion_count", "val", topNum);
            NoneFunc noneFunc = new NoneFunc(this.getTagKey());
            List<Map<String, Object>> queryResult = builder.func(tabStr, baseCondition, queryFunc, noneFunc);
            if (queryResult != null) {
                for (int i = 0; i < queryResult.size(); i++) {
                    Map<String, Object> funcVal = queryResult.get(i);
                    String key = String.valueOf(funcVal.get(this.getTagKey()));
                    result.add(new TopEntity(key, new BigDecimal(String.valueOf(funcVal.get("val")))));
                }
            }
            return result;
        }

    }
    ;

    private String describe;

    private String tagKey;

    FrontTopItem(String describe, String tagKey) {
        this.describe = describe;
        this.tagKey = tagKey;
    }

    public String getTagKey() {
        return tagKey;
    }

    public String getDescribe() {
        return describe;
    }

    public List<TopEntity> realTimeQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
        QueryCondition queryCondition = new QueryCondition("type", SqlCondition.eq, "UV");
        if (StringUtils.isNotBlank(baseCondition.getGroupKey())) {
            queryCondition.group(baseCondition.getGroupKey() + "," + this.getTagKey());
            baseCondition.setGroupKey(null);
        } else {
            queryCondition.group(this.getTagKey());
        }
        queryCondition.and(baseCondition);
        String tabStr = Constants.front_prefix.concat(FrontAgentType.PV_UV.name().toLowerCase());
        CountFunc countKey = new CountFunc("customerKey", "count");
        QueryResult queryResult = builder.group(tabStr, queryCondition, countKey);
        return handle(queryResult, topNum);
    }


    public List<TopEntity> oldDataQuery(InfluxTemplate.Builder builder, QueryCondition baseCondition, int topNum) {
        List<TopEntity> result = new ArrayList<>();
        String tabStr = Constants.cq_prefix.concat(this.name().toLowerCase()).concat(Constants.day);
        QueryFunc queryFunc = new TopFunc(this.getTagKey().concat("_count"), "val", topNum);
        NoneFunc noneFunc = new NoneFunc(this.getTagKey());
        List<Map<String, Object>> queryResult = builder.func(tabStr, baseCondition, queryFunc, noneFunc);
        if (queryResult != null) {
            for (int i = 0; i < queryResult.size(); i++) {
                Map<String, Object> funcVal = queryResult.get(i);
                String key = String.valueOf(funcVal.get(this.getTagKey()));
                result.add(new TopEntity(key, new BigDecimal(String.valueOf(funcVal.get("val")))));
            }
        }
        return result;
    }

    public List<TopEntity> handle(QueryResult queryResult, int topNum) {
        List<TopEntity> result = new ArrayList<>();
        List<QueryResult.Result> resultList =  queryResult.getResults();
        //把查询出的结果集转换成对应的实体对象，聚合成list
        for(QueryResult.Result results : resultList){
            List<QueryResult.Series> seriesList = results.getSeries();
            if(seriesList != null && seriesList.size() != 0) {
                for(QueryResult.Series series : seriesList){
                    String tagKey = series.getTags().get(this.getTagKey());
                    List<List<Object>> values = series.getValues();
                    if(values != null && values.size() != 0) {
                        result.add(new TopEntity(tagKey, new BigDecimal(String.valueOf(values.get(0).get(1)))));
                    }
                }
            }
        }
        result.sort((a, b) -> b.getVal().compareTo(a.getVal()));
        if (result.size() > topNum) {
            result = result.subList(0, topNum);
        }
        return result;
    }

}
