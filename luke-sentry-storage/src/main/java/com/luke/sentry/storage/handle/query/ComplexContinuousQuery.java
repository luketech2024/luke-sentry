package com.luke.sentry.storage.handle.query;

import lombok.Data;

/**
 * 复杂持续查询
 */
@Data
public class ComplexContinuousQuery {

    /**
     * 名称
     */
    private String name;

    /**
     * 来源
     */
    private String source;

    /**
     * 存入
     */
    private String into;

    /**
     * 间隔
     */
    private String interval;

    /**
     * 填充
     * @return
     */
    private String fill;

    /**
     * 查询条件
     */
    private QueryCondition queryCondition;

    /**
     * 重新采样间隔
     */
    private String resampleEvery;

    /**
     * 保留策略（默认三个月）
     */
    private String retentionPolicy = "90d";

    /**
     * 聚合函数
     */
    private QueryFunc[] funcs;


    // 分组键
    private String groupkey;
}
