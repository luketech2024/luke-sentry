package com.luke.sentry.storage.handle.query;

import java.util.Arrays;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

public class QueryCmd {

    private static final String UTC = "tz('Asia/Shanghai')";

    private String tabStr;

    private String[] fields;

    private QueryFunc[] funcs;

    private QueryCondition condition;

    private String lastSql;

    public QueryCmd(String tabStr, QueryCondition condition, String... fields) {
        if (StringUtils.isBlank(tabStr) || fields == null || fields.length <= 0) {
            throw new IllegalArgumentException("表名/字段名不能为空");
        }
        this.tabStr = tabStr;
        this.fields = fields;
        this.condition = condition;
    }

    public QueryCmd(String tabStr, QueryCondition condition, QueryFunc... funcs) {
        if (StringUtils.isBlank(tabStr) || funcs == null || funcs.length <= 0) {
            throw new IllegalArgumentException("表名/字段名不能为空");
        }
        this.tabStr = tabStr;
        this.funcs = funcs;
        this.condition = condition;
    }

    public void setLastSql(String lastSql) {
        this.lastSql = lastSql;
    }

    @Override
    public String toString() {
        String fieldStr;
        if (fields != null) {
            fieldStr = Arrays.stream(fields).collect(Collectors.joining(","));
        } else {
            fieldStr = Arrays.stream(funcs).map(m -> m.toString()).collect(Collectors.joining(","));
        }
        if (condition != null) {
            return String.format("select %s from \"%s\" %s %s", fieldStr, tabStr, condition, StringUtils.defaultString(lastSql, " ").concat(UTC));
        } else {
            return String.format("select %s from \"%s\" %s", fieldStr, tabStr, StringUtils.defaultString(lastSql, " ").concat(UTC));
        }
    }
}
