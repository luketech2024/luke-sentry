package com.luke.sentry.storage.repository;

import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.PageUtil;
import com.luke.sentry.common.page.PageResult;
import com.luke.sentry.storage.annotation.PointWarp;
import com.luke.sentry.storage.handle.PointHandler;
import com.luke.sentry.storage.handle.QueryResultHandler;
import com.luke.sentry.storage.handle.query.*;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.influxdb.InfluxDB;
import org.influxdb.dto.BatchPoints;
import org.influxdb.dto.Point;
import org.influxdb.dto.Query;
import org.influxdb.dto.QueryResult;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

@Slf4j
public class InfluxTemplate {

    private static final int batchCount = 500;

    /**
     * 时区
     */
    private static final String UTC = "tz('Asia/Shanghai')";

    private Supplier<InfluxDB> dbClient;

    private ContinuousQueryService cqService;

    private Map<String, Builder> builderMap = new ConcurrentHashMap<>();

    private Set<String> allDB = new HashSet<>();

    private String projectKey;

    public InfluxTemplate() {}

    public InfluxTemplate(Supplier<InfluxDB> dbClient, ContinuousQueryService cqService, String projectKey) {
        this.dbClient = dbClient;
        this.cqService = cqService;
        this.projectKey = projectKey;
    }

    /**
     * InfluxDB 构建
     * @param dbName
     * @return
     */
    public Builder influxBuild(String dbName) {
        return builderMap.computeIfAbsent(dbName, k -> new Builder(k));
    }

    /**
     * 获取所有数据库
     * @return
     */
    public Set<String> getDataBases() {
        Query query = new Query("SHOW DATABASES", null);
        QueryResult result = dbClient.get().query(query);
        List<List<Object>> databaseNames = result.getResults().get(0).getSeries().get(0).getValues();
        if (databaseNames != null) {
            for (List<Object> database : databaseNames) {
                allDB.add(database.get(0).toString());
            }
        }
        return this.allDB;
    }

    /**
     * 创建数据库
     * @param dbName
     * @return
     */
    public boolean createDatabase(String dbName) {
        Query query = new Query("create DATABASE \"" + dbName + "\"", null);
        dbClient.get().query(query);
        return true;
    }

    /**
     * 删除数据库
     * @param dbName
     * @return
     */
    public boolean dropDatabase(String dbName) {
        Query query = new Query("drop DATABASE \"" + dbName + "\"", null);
        dbClient.get().query(query);
        return true;
    }

    /**
     * 判断数据库是否存在
     * @param dbName
     * @return
     */
    public boolean databaseExists(String dbName) {
        boolean result = allDB.contains(dbName);
        if (!result) {
            Set<String> databases = getDataBases();
            result = databases.contains(dbName);
        }
        return result;
    }

    /**
     * 内部构建类
     */
    public final class Builder {

        /**
         * 数据库名称
         */
        private String dbName;


        /**
         * 数据库连接
         */
        private InfluxDB influxDB;


        Builder(String dbName) {
            this.dbName = dbName;
            this.influxDB = dbClient.get();
            this.influxDB.setDatabase(dbName);
        }

        /**
         * 创建数据库如果不存在
         * @return
         */
        public Builder createDBIfNotExists(String duration) {
            if (!databaseExists(dbName)) {
                InfluxTemplate.this.createDatabase(dbName);
                try {
                    // 默认保留时间
                    createRP("90d", true);
                } catch (Exception e) {
                    log.warn("创建存储策略异常，原因：{}", e);
                }
            }
            return this;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Builder)) return false;
            Builder builder = (Builder) o;
            return dbName.equals(builder.dbName) && influxDB.equals(projectKey);
        }

        @Override
        public int hashCode() {
            int result = Objects.hash(dbName, projectKey);
            result = 31 * result;
            return result;
        }

        /**
         * 创建存储策略(最少一小时)
         * @param duration less 1h
         * @return
         */
        public String createRP(String duration, boolean isDefault) {
            if (StringUtils.isNotBlank(duration)) {
                String rpName = this.dbName + "_" + duration;
                if (!getAllRP().contains(rpName)) {
                    String cmd = "CREATE RETENTION POLICY \"" + rpName + "\" ON \"" + this.dbName + "\" DURATION " + duration + " REPLICATION 1 ";
                    cmd += (isDefault ? " default" : " ");
                    Query query = new Query(cmd, this.dbName);
                    influxDB.query(query);
                }
                return rpName;
            }
            return null;
        }

        /**
         * 获取所有存储策略
         * @return
         */
        public List<String> getAllRP() {
            List<String> rpList = new ArrayList<>();
            Query query = new Query("SHOW retention policies on \"" + dbName +"\"", dbName);
            QueryResult result = influxDB.query(query);
            List<List<Object>> tabs = result.getResults().get(0).getSeries().get(0).getValues();
            if (tabs != null) {
                for (List<Object> tab : tabs) {
                    rpList.add(tab.get(0).toString());
                }
            }
            return rpList;
        }

        /**
         * 插入
         * @param obj
         */
        public void insert(Object obj) {
            influxDB.write(this.dbName, null, PointHandler.build(obj));
        }

        public void write(Point point) {
            influxDB.write(this.dbName, null, point);
        }


        /**
         * 批量插入
         * @param
         */
        public void batchInsert(List<? extends Object> list) {
            int totalPage = PageUtil.totalPage(list.size(), batchCount);
            // 分批次入库
            IntStream.range(0, totalPage).forEach(pageNo -> {
                BatchPoints.Builder batchPointBuilder = BatchPoints.database(this.dbName);
                ListUtil.page(pageNo, batchCount, list).forEach(obj -> PointHandler.build(obj, batchPointBuilder));
                influxDB.write(batchPointBuilder.build());
            });
        }

        public void insert(PointWarp pointWarp) {
            influxDB.write(this.dbName, null, pointWarp.getPoint());
        }

        public List<String> getAllTab() {
            List<String> tabList = new ArrayList<>();
            Query query = new Query("SHOW MEASUREMENTS", dbName);
            try {
                QueryResult result = influxDB.query(query);
                List<List<Object>> tabs = result.getResults().get(0).getSeries().get(0).getValues();
                if (tabs != null) {
                    for (List<Object> tab : tabs) {
                        tabList.add(tab.get(0).toString());
                    }
                }
            } catch (Exception e) {
                log.warn("查询AllTab异常，原因:{}", e.getMessage());
            }
            return tabList;
        }

        public String last(String tabStr, String field) {
            Query query = new Query("select last(\""+ field +"\") from \"" + tabStr + "\"", dbName);
            QueryResult result = influxDB.query(query);
            if (result != null && result.getResults()!= null && result.getResults().get(0).getSeries() != null) {
                List<List<Object>> vals = result.getResults().get(0).getSeries().get(0).getValues();
                if (vals != null) {
                    return String.valueOf(vals.get(0).get(1));
                }
            }
            return "";
        }


        /**
         * 查询整个表数据
         * @param tabStr
         * @return
         */
        public List<Map<String, Object>> queryAll(String tabStr) {
            Query query = new Query("select * from \"" + tabStr + "\" " + UTC, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToMap(queryResult);
        }

        public List<Map<String, Object>> query(String tabStr, QueryCondition queryCondition) {
            String cmd = "select * from \"" + tabStr + "\" ";
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            cmd += UTC;
            Query query = new Query(cmd, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToMap(queryResult);
        }

        public List<Map<String, Object>> query(String tabStr, QueryCondition queryCondition, String lastSql) {
            String cmd = "select * from \"" + tabStr + "\" ";
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            cmd += lastSql + UTC;
            Query query = new Query(cmd, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToMap(queryResult);
        }

        /**
         * 查询整个表数据
         * @param tabStr
         * @param cls
         * @param <T>
         * @return
         */
        public <T> List<T> queryAll(String tabStr, Class<T> cls) {
            Query query = new Query(new QueryCmd(tabStr, null, "*").toString(), dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToEntity(queryResult, cls);
        }

        public <T> List<T> query(String tabStr, QueryCondition queryCondition, Class<T> cls) {
            String cmd = new QueryCmd(tabStr, queryCondition, "*").toString();
            Query query = new Query(cmd, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToEntity(queryResult, cls);
        }

        public <T> PageResult<T> page(String tabStr, QueryCondition queryCondition, int page, int pageSize, Class<T> cls, QueryFunc... funcs) {
            // 查询总条数
            PageResult<T> bfPage = new PageResult<>();
            bfPage.setPage(page);
            bfPage.setSize(pageSize);
            CompletableFuture<Void> future = CompletableFuture.allOf(CompletableFuture.runAsync(() -> {
                BigDecimal count = count(tabStr, queryCondition);
                int total = count.intValue();
                bfPage.setTotal(total);
            }), CompletableFuture.supplyAsync(() -> {
                String lastSql = String.format(" order by time %s limit %d offset %d ", queryCondition.getOrderBy(), pageSize, (page - 1) * pageSize);
                QueryCmd cmd;
                if (funcs.length == 0) {
                    cmd = new QueryCmd(tabStr, queryCondition, "*");
                } else {
                    cmd = new QueryCmd(tabStr, queryCondition, funcs);
                }
                cmd.setLastSql(lastSql);
                Query query = new Query(cmd.toString(), dbName);
                QueryResult queryResult = influxDB.query(query);
                return queryResult;
            }).thenAccept(queryResult -> {
                bfPage.setRecords(QueryResultHandler.resultToEntity(queryResult, cls));
            }));
            // 主线程等待future执行完毕，这是因为CompletableFuture所执行的任务都被设定为守护线程，这意味着主线程执行完毕时，它即使没有执行完毕，程序也会关闭
            future.join();
            return bfPage;
        }

        public QueryResult query(String tabStr) {
            Query query = new Query(new QueryCmd(tabStr, null, "*").toString(), dbName);
            QueryResult result = influxDB.query(query);
            return result;
        }

        public List<String> getTagKeys(String tabStr) {
            List<String> tagKeys = new ArrayList<>();
            Query query = new Query("show tag keys from \"" + tabStr + "\"", dbName);
            QueryResult result = influxDB.query(query);
            // 兼容测量表不存在/没有写入tag的情况：Inﬂux 可能返回空结构，不能直接链式取值
            if (result == null
                    || result.getResults() == null
                    || result.getResults().isEmpty()
                    || result.getResults().get(0) == null
                    || result.getResults().get(0).getSeries() == null
                    || result.getResults().get(0).getSeries().isEmpty()
                    || result.getResults().get(0).getSeries().get(0) == null
                    || result.getResults().get(0).getSeries().get(0).getValues() == null) {
                return tagKeys;
            }
            List<List<Object>> tabs = result.getResults().get(0).getSeries().get(0).getValues();
            if (tabs != null) {
                for (List<Object> tab : tabs) {
                    if (tab != null && !tab.isEmpty() && tab.get(0) != null) {
                        tagKeys.add(tab.get(0).toString());
                    }
                }
            }
            return tagKeys;
        }

        public List<String> getFieldKeys(String tabStr) {
            List<String> keys = new ArrayList<>();
            Query query = new Query("show field keys from \"" + tabStr + "\"", dbName);
            QueryResult result = influxDB.query(query);
            // 同样兼容测量表不存在/没有field写入的情况
            if (result == null
                    || result.getResults() == null
                    || result.getResults().isEmpty()
                    || result.getResults().get(0) == null
                    || result.getResults().get(0).getSeries() == null
                    || result.getResults().get(0).getSeries().isEmpty()
                    || result.getResults().get(0).getSeries().get(0) == null
                    || result.getResults().get(0).getSeries().get(0).getValues() == null) {
                return keys;
            }
            List<List<Object>> tabs = result.getResults().get(0).getSeries().get(0).getValues();
            if (tabs != null) {
                for (List<Object> tab : tabs) {
                    if (tab != null && !tab.isEmpty() && tab.get(0) != null) {
                        keys.add(tab.get(0).toString());
                    }
                }
            }
            return keys;
        }

        /**
         * 聚合函数查询
         * @param tabStr
         * @param queryCondition
         * @param funcs
         */
        public List<Map<String, Object>> func(String tabStr, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            Query query = new Query(queryCmd.toString(), dbName);
            QueryResult result = influxDB.query(query);
            return QueryResultHandler.resultToMap(result);
        }

        /**
         * 聚合函数查询（指定保留策略）
         * @param tabStr 表名
         * @param retentionPolicy 保留策略（如："365d"）
         * @param queryCondition 查询条件
         * @param funcs 聚合函数
         * @return 查询结果
         */
        public List<Map<String, Object>> funcWithRP(String tabStr, String retentionPolicy, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }

            // 构造带保留策略的SQL - 完整格式："数据库名"."数据库名_保留策略"."表名"
            String originalSql = queryCmd.toString();
            String rpName = dbName + "_" + retentionPolicy; // 保留策略名：dbName_365d
            String rpTabStr = String.format("\"%s\".\"%s\".\"%s\"", dbName, rpName, tabStr);
            String sqlWithRP = originalSql.replace("\"" + tabStr + "\"", rpTabStr);

            Query query = new Query(sqlWithRP, dbName);
            QueryResult result = influxDB.query(query);
            return QueryResultHandler.resultToMap(result);
        }

        public QueryResult group(String tabStr, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            Query query = new Query(queryCmd.toString(), dbName);
            QueryResult result = influxDB.query(query);
            return result;
        }

        /**
         * 分组查询（指定保留策略）
         * @param tabStr 表名
         * @param retentionPolicy 保留策略（如："365d"）
         * @param queryCondition 查询条件
         * @param funcs 聚合函数
         * @return 查询结果
         */
        public QueryResult groupWithRP(String tabStr, String retentionPolicy, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }

            // 构造带保留策略的SQL - 完整格式："数据库名"."数据库名_保留策略"."表名"
            String originalSql = queryCmd.toString();
            String rpName = dbName + "_" + retentionPolicy; // 保留策略名：dbName_365d
            String rpTabStr = String.format("\"%s\".\"%s\".\"%s\"", dbName, rpName, tabStr);
            String sqlWithRP = originalSql.replace("\"" + tabStr + "\"", rpTabStr);

            Query query = new Query(sqlWithRP, dbName);
            QueryResult result = influxDB.query(query);
            return result;
        }

        public QueryResult groupAndOrder(String tabStr, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            String lastSql = String.format(" order by time %s ", queryCondition.getOrderBy());
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            queryCmd.setLastSql(lastSql);
            Query query = new Query(queryCmd.toString(), dbName);
            QueryResult result = influxDB.query(query);
            return result;
        }

        /**
         * 分组排序查询（指定保留策略）
         * @param tabStr 表名
         * @param retentionPolicy 保留策略（如："365d"）
         * @param queryCondition 查询条件
         * @param funcs 聚合函数
         * @return 查询结果
         */
        public QueryResult groupAndOrderWithRP(String tabStr, String retentionPolicy, QueryCondition queryCondition, QueryFunc... funcs) {
            QueryCmd queryCmd;
            String lastSql = String.format(" order by time %s ", queryCondition.getOrderBy());
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            queryCmd.setLastSql(lastSql);

            // 构造带保留策略的SQL - 完整格式："数据库名"."数据库名_保留策略"."表名"
            String originalSql = queryCmd.toString();
            String rpName = dbName + "_" + retentionPolicy; // 保留策略名：dbName_365d
            String rpTabStr = String.format("\"%s\".\"%s\".\"%s\"", dbName, rpName, tabStr);
            String sqlWithRP = originalSql.replace("\"" + tabStr + "\"", rpTabStr);

            Query query = new Query(sqlWithRP, dbName);
            QueryResult result = influxDB.query(query);
            return result;
        }

        public QueryResult groupWithTagsFlag(String tabStr, QueryCondition queryCondition, QueryFunc... funcs){
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            String cmd = queryCmd.toString();
            Query query = null;
            if (cmd.contains(queryCondition.getJoiner())) {
                String tarWhere = cmd.substring(cmd.lastIndexOf(queryCondition.getJoiner())), preWhere = tarWhere;
                List<String> tagKeys = getTagKeys(tabStr);
                for (String tag : tagKeys) {
                    if (tarWhere.contains(tag)) {
                        String tar = "\""+tag+"\"";
                        tarWhere = tarWhere.replaceFirst(tar, tar.concat("::tag"));
                    }
                }
                query = new Query(cmd.replace(preWhere, tarWhere), dbName);
            }else {// no where
                query = new Query(cmd, dbName);
            }
            return influxDB.query(query);
        }

        /**
         * 聚合函数查询
         * @param tabStr
         * @param queryCondition
         * @param funcs
         */
        public <T> List<T> func(String tabStr, QueryCondition queryCondition, Class<T> cls, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            Query query = new Query(queryCmd.toString(), dbName);
            QueryResult result = influxDB.query(query);
            return QueryResultHandler.resultToEntity(result, cls);
        }

        public <T> T getOne(String tabStr, QueryCondition queryCondition, Class<T> cls, QueryFunc... funcs) {
            QueryCmd queryCmd;
            if (funcs.length == 0) {
                queryCmd = new QueryCmd(tabStr, queryCondition, "*");
            } else {
                queryCmd = new QueryCmd(tabStr, queryCondition, funcs);
            }
            String lastSql = String.format(" order by time %s limit 1 ", queryCondition.getOrderBy());
            queryCmd.setLastSql(lastSql);
            Query query = new Query(queryCmd.toString(), dbName);
            QueryResult result = influxDB.query(query);
            List<T> list = QueryResultHandler.resultToEntity(result, cls);
            if (list == null || list.isEmpty()) {
                return null;
            }
            return list.get(0);
        }

        /**
         * 统计条数
         * @param tabStr
         * @return
         */
        public BigDecimal count(String tabStr, QueryCondition queryCondition) {
            String cmd = "select count(\"%s\") from \"" + tabStr + "\" ";
            List<String> keys = getFieldKeys(tabStr);
            cmd = String.format(cmd, keys.get(0));
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            cmd += " " + UTC;
            Query query = new Query(cmd, dbName);
            QueryResult result = influxDB.query(query);
            if (result.getResults() != null && result.getResults().get(0).getSeries() != null) {
                Object val = result.getResults().get(0).getSeries().get(0).getValues().get(0).get(1);
                return new BigDecimal(String.valueOf(val));
            } else {
                return BigDecimal.ZERO;
            }
        }

        /**
         * 求指定字段平均值
         * @return
         */
        public BigDecimal mean(String tabStr, String field, QueryCondition queryCondition) {
            String cmd = "select mean(\""+ field +"\") from \"" + tabStr + "\" " + UTC;
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            Query query = new Query(cmd, dbName);
            QueryResult result = influxDB.query(query);
            Object val = result.getResults().get(0).getSeries().get(0).getValues().get(0).get(1);
            return new BigDecimal(String.valueOf(val));
        }

        /**
         * 求指定字段的最大差值
         */
        public BigDecimal spread(String tabStr, String field, QueryCondition queryCondition) {
            String cmd = "select spread(\""+ field +"\") from \"" + tabStr + "\" "  + UTC;
            if (queryCondition != null) {
                cmd += queryCondition;
            }
            Query query = new Query(cmd, dbName);
            QueryResult result = influxDB.query(query);
            Object val = result.getResults().get(0).getSeries().get(0).getValues().get(0).get(1);
            return new BigDecimal(String.valueOf(val));
        }

        public <T> List<T> query(String tabStr, Map<String, String> fieldMap, QueryCondition queryCondition, Class<T> cls) {
            String cmd = "select %s from \"" + tabStr + "\"";
            if (fieldMap != null && !fieldMap.isEmpty()) {
                String fieldStr = fieldMap.entrySet().stream().map(m -> {
                    String str = m.getKey();
                    if (m.getValue() != null) {
                        str += " as " + m.getValue();
                    }
                    return str;
                }).collect(Collectors.joining(","));
                cmd = String.format(cmd, fieldStr);
            } else {
                cmd = String.format(cmd, "*");
            }
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            Query query = new Query(cmd, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToEntity(queryResult, cls);
        }

        public List<Map<String, Object>> query(String tabStr, Map<String, String> fieldMap, QueryCondition queryCondition) {
            String cmd = "select %s from \"" + tabStr + "\"";
            if (fieldMap != null && !fieldMap.isEmpty()) {
                String fieldStr = fieldMap.entrySet().stream().map(m -> {
                    String str = m.getKey();
                    if (m.getValue() != null) {
                        str += " as " + m.getValue();
                    }
                    return str;
                }).collect(Collectors.joining(","));
                cmd = String.format(cmd, fieldStr);
            } else {
                cmd = String.format(cmd, "*");
            }
            if (queryCondition != null) {
                cmd += queryCondition.toString();
            }
            Query query = new Query(cmd, dbName);
            QueryResult queryResult = influxDB.query(query);
            return QueryResultHandler.resultToMap(queryResult);
        }

        /**
         * 持续查询
         * @return
         */
        public String createCQ(ContinuousQuery cq) {
            return cqService.create(influxDB, cq, dbName);
        }


        /**
         * 复杂持续查询
         * @return
         */
        public String createCQ(ComplexContinuousQuery cq) {
            return cqService.create(influxDB, cq, dbName);
        }




        public boolean deleteCQ(String cqName) {
            return cqService.drop(influxDB, dbName, cqName);
        }

        /**
         * 存在CQ?
         * @return
         */
        public boolean existCQ(String cqName) {
            return cqService.isExist(influxDB, dbName, cqName);
        }

        public boolean delete(String tabStr, QueryCondition queryCondition) {
            String cmd = "delete from \"" + tabStr + "\" " ;
            cmd += queryCondition;
            Query query = new Query(cmd, dbName);
            try {
                QueryResult result = influxDB.query(query);
                log.info("删除{}，响应:{}", cmd, result);
                return true;
            } catch (Exception e) {
                log.warn("删除：{}，发生异常:{}", cmd, e.getMessage());
                return false;
            }
        }
    }

}
