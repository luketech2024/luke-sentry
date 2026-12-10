package com.luke.sentry.common.db;

/**
 * 查询条件类型。
 */
public enum SqlCondition {
    /** 等于 */
    eq,
    /** 不等于 */
    ne,
    /** 小于 */
    lt,
    /** 小于等于 */
    le,
    /** 大于 */
    gt,
    /** 大于等于 */
    ge,
    /** 模糊匹配 */
    like,
    /** 左模糊 */
    left_like,
    /** 右模糊 */
    right_like,
    /** 集合包含 */
    in,
    /** 区间 */
    bt,
    /** 正序 */
    asc,
    /** 倒序 */
    desc
}
