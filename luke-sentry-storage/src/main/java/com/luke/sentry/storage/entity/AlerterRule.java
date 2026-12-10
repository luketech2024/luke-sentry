package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

/**
 * Table: alerter_rule
 */
@TableName("alerter_rule")
@Data
public class AlerterRule {

    /** 主键id */
    @TableId(value = "id", type = IdType.INPUT)
    private Integer id;

    /** 告警名称 */
    private String alerterName;

    /** 异常规则ID */
    private Integer excepRuleId;

    @TableField(exist = false)
    private String excepRuleName;

    /** 应用名称 */
    private String appName;

    /** 数据类型，前端：js、后端：api接口 */
    private String targetKey;

    /**
     * 检查周期数值
     */
    private Integer checkNumber;

    /** 检查周期：m 分 h 小时 d 天 */
    private String checkCycle;

    /** 命中次数 */
    private Integer hitCount;

    /** 通知方式： 站点、钉钉、短信、电话 */
    private String noticeMethod;

    /** 通知方式配置，json */
    private String noticeConfig;

    /** 用户id，多个逗号隔开 */
    private String noticeUsers;

    /**
     * 状态：启用、禁用
     */
    private Integer enableStatus;

    /** 信息模板 */
    private String msgTemplate;

    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;


}
