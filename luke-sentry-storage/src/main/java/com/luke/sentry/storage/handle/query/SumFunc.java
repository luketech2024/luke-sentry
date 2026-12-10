package com.luke.sentry.storage.handle.query;

/**
 * 加合运算
 */
public class SumFunc extends QueryFunc {

    public SumFunc(String field, String alias) {
        super("sum", field, alias);
    }

    public SumFunc(String field) {
        super("sum", field);
    }
}
