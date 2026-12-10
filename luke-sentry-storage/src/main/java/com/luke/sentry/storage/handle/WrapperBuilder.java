package com.luke.sentry.storage.handle;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.common.exception.SentryException;
import java.util.Collection;
import java.util.List;

/**
 * 把 {@link ConditionFilter} 列表转换为 MyBatis-Plus 查询条件。
 * 列名来自代码中的 {@code @Query} 注解（非用户输入），值以参数方式绑定；值为空的条件会被忽略。
 */
public final class WrapperBuilder {

    private WrapperBuilder() {
    }

    public static <T> QueryWrapper<T> build(List<ConditionFilter> filters) {
        QueryWrapper<T> wrapper = new QueryWrapper<>();
        if (filters == null) {
            return wrapper;
        }
        for (ConditionFilter f : filters) {
            Object v = f.getValue();
            if (v == null) {
                continue;
            }
            String col = f.getColumn();
            switch (f.getType()) {
                case eq:
                    wrapper.eq(col, v);
                    break;
                case ne:
                    wrapper.ne(col, v);
                    break;
                case gt:
                    wrapper.gt(col, v);
                    break;
                case ge:
                    wrapper.ge(col, v);
                    break;
                case lt:
                    wrapper.lt(col, v);
                    break;
                case le:
                    wrapper.le(col, v);
                    break;
                case like:
                    wrapper.like(col, v);
                    break;
                case left_like:
                    wrapper.likeLeft(col, v);
                    break;
                case right_like:
                    wrapper.likeRight(col, v);
                    break;
                case in:
                    if (v instanceof Collection && !((Collection<?>) v).isEmpty()) {
                        wrapper.in(col, (Collection<?>) v);
                    }
                    break;
                default:
                    throw new SentryException("不支持的条件类型：" + f.getType());
            }
        }
        return wrapper;
    }
}
