package com.luke.sentry.storage.handle.query;

/**
 * last 函数：返回时间戳最近的值
 */
public class LastFunc extends QueryFunc {

    public LastFunc(String field) {
        super("last", field);
    }

    public LastFunc(String field, String alias) {
        super("last", field, alias);
    }
}
