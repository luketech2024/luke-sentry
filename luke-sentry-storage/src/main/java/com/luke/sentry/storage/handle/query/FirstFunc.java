package com.luke.sentry.storage.handle.query;

/**
 * first 函数：返回时间戳最早的值
 */
public class FirstFunc extends QueryFunc {

    public FirstFunc(String field) {
        super("first", field);
    }

    public FirstFunc(String field, String alias) {
        super("first", field, alias);
    }
}
