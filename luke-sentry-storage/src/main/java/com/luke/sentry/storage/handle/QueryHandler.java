package com.luke.sentry.storage.handle;

import cn.hutool.core.util.ReflectUtil;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.storage.annotation.Query;
import com.luke.sentry.storage.handle.query.QueryCondition;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.lang3.StringUtils;

public class QueryHandler {

    public static QueryCondition buildCondition(Object obj) {
        return transList(buildConditionFilters(obj));
    }

    private static QueryCondition transList(List<ConditionFilter> filterList) {
        if (filterList == null || filterList.isEmpty()) {
            return null;
        }
        QueryCondition queryCondition = new QueryCondition(filterList.get(0));
        queryCondition.and(transList(filterList.subList(1, filterList.size())));
        return queryCondition;
    }

    public static List<ConditionFilter> buildConditionFilters(Object obj) {
        List<ConditionFilter> filterList = new ArrayList<>();
        Field[] fields = ReflectUtil.getFields(obj.getClass());
        for (Field field : fields) {
            Query qry = field.getAnnotation(Query.class);
            // 被@Query注解修饰的字段，且值不为null
            if (qry != null && ReflectUtil.getFieldValue(obj, field) != null) {
                ConditionFilter conditionFilter = new ConditionFilter();
                conditionFilter.setColumn(StringUtils.defaultIfBlank(qry.alias(), field.getName()));
                conditionFilter.setType(qry.condition());
                conditionFilter.setValue(ReflectUtil.getFieldValue(obj, field));
                filterList.add(conditionFilter);
            }
        }
        return filterList;
    }
}
