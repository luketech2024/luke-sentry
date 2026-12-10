package com.luke.sentry.storage.handle;

import cn.hutool.core.date.DatePattern;
import cn.hutool.core.date.DateUtil;
import cn.hutool.core.util.NumberUtil;
import cn.hutool.core.util.TypeUtil;
import com.alibaba.fastjson.util.TypeUtils;
import com.luke.sentry.common.exception.SentryException;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.storage.handle.query.QueryCondition;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Date;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringEscapeUtils;
import org.apache.commons.lang3.math.NumberUtils;

public class ConditionHandler {

    /**
     * 条件解析
     * @return
     */
    public static String parse(QueryCondition queryCondition) {
        ConditionFilter filter = queryCondition.getFilter();
        if (filter.getValue() != null) {
            StringBuilder sb = new StringBuilder(queryCondition.getJoiner());
            switch (queryCondition.getFilter().getType()) {
                case in:
                    sb.append(splicingCollect(filter.getColumn(), "=", (Collection)filter.getValue()));
                    break;
                case eq:
                    sb.append(splicing(filter.getColumn(), "=", filter.getValue()));
                    break;
                case ne:
                    sb.append(splicing(filter.getColumn(), "!=", filter.getValue()));
                    break;
                case lt:
                    sb.append(splicing(filter.getColumn(), "<", filter.getValue()));
                    break;
                case le:
                    sb.append(splicing(filter.getColumn(), "<=", filter.getValue()));
                    break;
                case gt:
                    sb.append(splicing(filter.getColumn(), ">", filter.getValue()));
                    break;
                case ge:
                    sb.append(splicing(filter.getColumn(), ">=", filter.getValue()));
                    break;
                case like: // 正则查询
                    // 特殊字符转义
                    String valStr = filter.getValue().toString().replaceAll("\\\\", "");
                    valStr = valStr.replaceAll("/", "\\\\/");
                    valStr = valStr.replaceAll("\\[", "\\\\[");
                    sb.append("\"" + filter.getColumn() + "\" =~ /" + valStr + "/");
                    break;
                case left_like: right_like: bt: asc: desc:
                throw new SentryException("不支持的条件类型：" + filter.getType());
                default:
                    break;
            }
            return sb.toString();
        } else {
            return "";
        }
    }

    private static String splicing(String name, String cd, Object val) {
        if (val instanceof Date) {
            val = DateUtil.format((Date) val, DatePattern.NORM_DATETIME_FORMAT);
        }
        if (val.getClass() == int.class || val.getClass() == long.class || val.getClass() == double.class
                || val instanceof Integer || val instanceof Long
                || val instanceof Double) {
            return "\"" + name + "\" " + cd + val + " ";
        }
        return "\"" + name + "\" " + cd + " '" + val + "' ";
    }

    public static String splicingCollect(String name, String cd, Collection vals) {
        Collection<String> filters = new ArrayList<>();
        for (Object val : vals) {
            filters.add(splicing(name, cd, val));
        }
        return filters.stream().collect(Collectors.joining(" OR ", "(", ")"));
    }

}
