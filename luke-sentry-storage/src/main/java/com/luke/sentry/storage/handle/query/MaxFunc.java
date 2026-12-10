package com.luke.sentry.storage.handle.query;

/**
 * count 统计函数
 */
public class MaxFunc extends QueryFunc {

    public MaxFunc(String field) {
        super("max", field);
    }

    public MaxFunc(String field, String alias) {
        super("max", field, alias);
    }
}
