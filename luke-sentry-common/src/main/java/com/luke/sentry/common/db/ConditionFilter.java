package com.luke.sentry.common.db;

import java.io.Serializable;

/**
 * 单个过滤条件：列、条件类型、值。
 */
public class ConditionFilter implements Serializable {

    private static final long serialVersionUID = 1L;

    private String column;

    private SqlCondition type;

    private Object value;

    public ConditionFilter() {
    }

    public ConditionFilter(String column, SqlCondition type, Object value) {
        this.column = column;
        this.type = type;
        this.value = value;
    }

    public String getColumn() {
        return column;
    }

    public void setColumn(String column) {
        this.column = column;
    }

    public SqlCondition getType() {
        return type;
    }

    public void setType(SqlCondition type) {
        this.type = type;
    }

    public Object getValue() {
        return value;
    }

    public void setValue(Object value) {
        this.value = value;
    }
}
