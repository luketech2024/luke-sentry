package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * Table: excep_rule
 */
@TableName("excep_rule")
@Data
public class ExcepRule {

    /** 主键id */
    @TableId(value = "id", type = IdType.INPUT)
    private Integer id;

    /**
     * 规则名称
     */
    private String ruleName;

    /** 应用名称 */
    private String appName;

    /** 数据类型，前端：js、后端：api接口 */
    private String targetKey;

    /** 条件项 */
    private String ruleItem;

    /** 备注 */
    private String remark;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 表达式
     */
    private String expression;

    /**
     * 状态：启用、禁用
     */
    private Integer enableStatus;

    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;

}
