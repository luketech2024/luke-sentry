package com.luke.sentry.storage.handle.query;

import cn.hutool.core.util.ObjectUtil;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.handle.ConditionHandler;
import java.io.Serializable;
import org.apache.commons.lang3.StringUtils;

/**
 * 查询条件
 */
public class QueryCondition implements Serializable {

    /**
     * 连接符
     */
    private String joiner = " WHERE ";

    /**
     * 条件过滤器
     */
    private ConditionFilter filter;

    /**
     * 下一个条件
     */
    private QueryCondition nextCondition;

    private String groupKey;

    /**
     * 排序，正序、倒序，默认倒序
     */
    private String orderBy = SqlCondition.desc.name();

    public QueryCondition(ConditionFilter filter) {
        this.filter = filter;
    }

    public QueryCondition(String column, SqlCondition type, Object value) {
        this.filter = new ConditionFilter();
        this.filter.setValue(value);
        this.filter.setType(type);
        this.filter.setColumn(column);
    }

    public QueryCondition(String joiner, ConditionFilter filter) {
        this.joiner = joiner;
        this.filter = filter;
    }

    public QueryCondition(String groupByKey) {
        this.groupKey = groupByKey;
    }

    public QueryCondition and(ConditionFilter nextFilter) {
        QueryCondition cur = this;
        while (cur.nextCondition != null) {
            cur = cur.nextCondition;
        }
        cur.nextCondition = new QueryCondition(" AND ", nextFilter);
        return cur.nextCondition;
    }

    public QueryCondition and(QueryCondition nextCondition) {
        if (nextCondition == null) {
            return this;
        } else {
            QueryCondition nxtQryCdt = ObjectUtil.clone(nextCondition);
            nxtQryCdt.joiner = " AND ";
            this.nextCondition = nxtQryCdt;
            return nextCondition;
        }
    }

    public QueryCondition or(QueryCondition nextCondition) {
        if (nextCondition == null) {
            return this;
        } else {
            QueryCondition nxtQryCdt = ObjectUtil.clone(nextCondition);
            nxtQryCdt.joiner = " OR ";
            this.nextCondition = nxtQryCdt;
            return nextCondition;
        }
    }

    public QueryCondition and(String column, SqlCondition type, Object value) {
        ConditionFilter conditionFilter = new ConditionFilter();
        conditionFilter.setColumn(column);
        conditionFilter.setType(type);
        conditionFilter.setValue(value);
        return this.and(conditionFilter);
    }

    public QueryCondition or(ConditionFilter nextFilter) {
        QueryCondition cur = this;
        while (cur.nextCondition != null) {
            cur = cur.nextCondition;
        }
        cur.nextCondition = new QueryCondition(" OR ", nextFilter);
        return cur.nextCondition;
    }

    public QueryCondition or(String column, SqlCondition type, Object value) {
        ConditionFilter conditionFilter = new ConditionFilter();
        conditionFilter.setColumn(column);
        conditionFilter.setType(type);
        conditionFilter.setValue(value);
        return this.or(conditionFilter);
    }

    public void group(String groupKey) {
        this.groupKey = groupKey;
    }

    /**
     * 条件解析
     * @return SQL string
     */
    public String toString() {
        StringBuilder sb = new StringBuilder(ConditionHandler.parse(this));
        if (this.nextCondition != null) {
            sb.append(this.nextCondition);
        }
        if (StringUtils.isNotBlank(this.groupKey)){
            sb.append(" group by ".concat(this.groupKey));
        }
        return sb.toString();
    }

    public ConditionFilter getFilter() {
        return filter;
    }

    public String getJoiner() {
        return joiner;
    }

    public String getGroupKey() {
        return groupKey;
    }

    public void setGroupKey(String groupKey) {
        this.groupKey = groupKey;
    }

    public void setOrderBy(String orderBy) {
        this.orderBy = orderBy;
    }

    public String getOrderBy() {
        return orderBy;
    }
}
