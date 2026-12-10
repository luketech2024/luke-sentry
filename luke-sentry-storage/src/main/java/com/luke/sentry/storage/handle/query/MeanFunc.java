package com.luke.sentry.storage.handle.query;

/**
 * 平均数
 */
public class MeanFunc extends QueryFunc {

    public MeanFunc(String field, String alias) {
        super("mean", field, alias);
    }

    public MeanFunc(String field) {
        super("mean", field);
    }
}
