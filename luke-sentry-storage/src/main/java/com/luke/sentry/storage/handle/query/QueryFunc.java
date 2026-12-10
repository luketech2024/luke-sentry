package com.luke.sentry.storage.handle.query;

import org.apache.commons.lang3.StringUtils;

public abstract class QueryFunc {

    protected String func;

    protected String field;

    protected String alias;

    private QueryFunc nestedFunc;

    public QueryFunc(String func, String field, String alias) {
        if (StringUtils.isBlank(func)) {
            throw new IllegalArgumentException("函数/字段名不能为空");
        }
        this.func = func;
        this.field = field;
        this.alias = alias;
    }

    public void setNestedFunc(QueryFunc nestedFunc) {
        this.nestedFunc = nestedFunc;
    }

    public QueryFunc(String func, String field) {
        this(func, field, null);
    }

    @Override
    public String toString() {
        String funcStr = func.concat("(%s)");
        if (nestedFunc != null) {
            funcStr = String.format(funcStr, nestedFunc);
        } else {
            if (!"*".equals(field) || !(field.startsWith("/") && field.endsWith("/"))) {
                funcStr = String.format(funcStr, "\""+ field +"\"");
            } else {
                funcStr = String.format(funcStr, field);
            }
        }
        if (StringUtils.isNotBlank(alias)) {
            funcStr = funcStr + " as \"" + alias + "\"";
        }
        return funcStr;
    }
}
