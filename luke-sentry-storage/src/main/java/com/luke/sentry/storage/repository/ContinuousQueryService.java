package com.luke.sentry.storage.repository;

import com.luke.sentry.storage.handle.query.ComplexContinuousQuery;
import com.luke.sentry.storage.handle.query.ContinuousQuery;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.influxdb.InfluxDB;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.stream.Collectors;

/**
 * influxdb 持续查询
 */
@Component
@Slf4j
class ContinuousQueryService {

    /**
     * 缓存
     */
    private static final Map<String, CopyOnWriteArraySet<String>> cqCache = new ConcurrentHashMap<>();

    /**
     * 创建持续查询
     * @param influxDB
     * @param continuousQuery
     * @return
     */
    public String create(InfluxDB influxDB, ContinuousQuery continuousQuery, String dbName) {
        cqCache.computeIfAbsent(dbName, k -> new CopyOnWriteArraySet<>());
        String cqName = continuousQuery.getName();
        // 保存
        String cqStr = prase(continuousQuery, dbName);
        try {
            Query query = new Query(cqStr, dbName);
            QueryResult queryResult = influxDB.query(query);
            log.info("创建CQ：{}， 响应：{}", cqName, queryResult);
            cqCache.get(dbName).add(cqName);
        } catch (Exception e) {
            log.warn("保存CQ：" + continuousQuery.getName() + " 异常，原因：{}", e);
        }
        return cqName;
    }


    /**
     * 创建复杂持续查询
     * @param influxDB
     * @param continuousQuery
     * @return
     */
    public String create(InfluxDB influxDB, ComplexContinuousQuery continuousQuery, String dbName) {
        cqCache.computeIfAbsent(dbName, k -> new CopyOnWriteArraySet<>());
        String cqName = continuousQuery.getName();
        // 保存
        String cqStr = prase(continuousQuery, dbName);
        try {
            Query query = new Query(cqStr, dbName);
            QueryResult queryResult = influxDB.query(query);
            log.info("创建CQ：{}， 响应：{}", cqName, queryResult);
            cqCache.get(dbName).add(cqName);
        } catch (Exception e) {
            log.warn("保存CQ：" + continuousQuery.getName() + " 异常，原因：{}", e);
        }
        return cqName;
    }

    public boolean drop(InfluxDB influxDB, String dbName, String cqName) {
        CopyOnWriteArraySet<String> sets = cqCache.get(dbName);
        if (sets != null) {
            sets.remove(cqName);
        }
        try {
            Query query = new Query("drop CONTINUOUS QUERY \"" + cqName + "\" ON \"" + dbName + "\"", dbName);
            influxDB.query(query);
        } catch (Exception e) {
            log.warn("删除CQ: " + cqName + "异常，原因：{}", e);
            return false;
        }
        return true;
    }

    /**
     * 存在与否
     * @param dbName
     * @param cqName
     * @return
     */
    public boolean isExist(InfluxDB influxDB, String dbName, String cqName) {
        cqCache.computeIfAbsent(dbName, k -> new CopyOnWriteArraySet<>());
        boolean exist = cqCache.get(dbName).contains(cqName);
        if (!exist) {
            Query query = new Query("SHOW CONTINUOUS QUERIES", dbName);
            try {
                QueryResult queryResult = influxDB.query(query);
                exist = queryResult.getResults().get(0).getSeries().stream().filter(f -> f.getName().equals(dbName) && f.getValues() != null).flatMap(m -> m.getValues().stream()).anyMatch(l -> l.contains(cqName));
                if (exist) cqCache.get(dbName).add(cqName);
            } catch (Exception e) {
                log.warn("查询CQ: " + cqName + "异常，原因：", e);
            }
        }
        return exist;
    }

    /**
     * 解析CQ语句
     * @return
     */
    public String prase(ContinuousQuery cq, String dbName) {
        StringBuilder sb = new StringBuilder("CREATE CONTINUOUS QUERY");
        sb.append(" \"" + cq.getName() + "\"");sb.append(" ON \"" + dbName + "\"");
        if (StringUtils.isNotBlank(cq.getResampleEvery())) {
            sb.append(" RESAMPLE EVERY " + cq.getResampleEvery());
        }
        sb.append(" BEGIN ");
        sb.append(" select ");
        sb.append(cq.getFunc().toString());
        if (StringUtils.isNotBlank(cq.getRetentionPolicy())) {
            sb.append(String.format(" INTO \"%s\".\"%s\" ", dbName + "_" + cq.getRetentionPolicy(), cq.getInto()));
        } else {
            sb.append(" INTO \"" + cq.getInto() + "\" ");
        }
        sb.append(" FROM \"" + cq.getSource() + "\" ");
        if (cq.getQueryCondition() != null) {
            sb.append(cq.getQueryCondition());
        }
        sb.append(" GROUP BY time(" + cq.getInterval() + ")");
        if (StringUtils.isNotBlank(cq.getGroupkey())) {
            sb.append(","+cq.getGroupkey());
        }
        if (cq.getFill() != null) {
            sb.append(" fill(" +cq.getFill()+ ")");
        }
        sb.append(" END");
        return sb.toString();
    }

    /**
     * 解析复杂CQ语句
     * @return
     */
    public String prase(ComplexContinuousQuery cq, String dbName) {
        StringBuilder sb = new StringBuilder("CREATE CONTINUOUS QUERY");
        sb.append(" \"" + cq.getName() + "\"");sb.append(" ON \"" + dbName + "\"");
        if (StringUtils.isNotBlank(cq.getResampleEvery())) {
            sb.append(" RESAMPLE EVERY " + cq.getResampleEvery());
        }
        sb.append(" BEGIN ");
        sb.append(" select ");

        String fieldStr = Arrays.stream(cq.getFuncs()).map(m -> m.toString()).collect(Collectors.joining(","));;
        sb.append(fieldStr);

        if (StringUtils.isNotBlank(cq.getRetentionPolicy())) {
            sb.append(String.format(" INTO \"%s\".\"%s\" ", dbName + "_" + cq.getRetentionPolicy(), cq.getInto()));
        } else {
            sb.append(" INTO \"" + cq.getInto() + "\" ");
        }
        sb.append(" FROM \"" + cq.getSource() + "\" ");
        if (cq.getQueryCondition() != null) {
            sb.append(cq.getQueryCondition());
        }
        sb.append(" GROUP BY time(" + cq.getInterval() + ")");
        if (StringUtils.isNotBlank(cq.getGroupkey())) {
            sb.append(","+cq.getGroupkey());
        }
        if (cq.getFill() != null) {
            sb.append(" fill(" +cq.getFill()+ ")");
        }
        sb.append(" END");
        return sb.toString();
    }

}
