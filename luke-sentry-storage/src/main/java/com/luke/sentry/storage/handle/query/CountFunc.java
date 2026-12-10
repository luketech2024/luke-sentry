package com.luke.sentry.storage.handle.query;

/**
 * count 统计函数
 */
public class CountFunc extends QueryFunc {

    public CountFunc(String field) {
        super("count", field);
    }

    public CountFunc(String field, String alias) {
        super("count", field, alias);
    }
}
