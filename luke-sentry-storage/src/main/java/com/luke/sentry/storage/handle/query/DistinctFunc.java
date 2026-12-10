package com.luke.sentry.storage.handle.query;

/**
 * DISTINCT 函数
 */
public class DistinctFunc extends QueryFunc {

    public DistinctFunc(String field) {
        super("distinct", field);
    }

    public DistinctFunc(String field, String alias) {
        super("distinct", field, alias);
    }
}
