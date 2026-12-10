package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * Table: alerter_threshold
 */
@Data
@TableName("alerter_threshold")
public class AlerterThreshold {

    /** 主键id */
    @TableId(value = "id", type = IdType.INPUT)
    private Integer id;

    /** 告警名称 */
    private String alerterName;

    /** 应用名称 */
    private String appName;

    /** 数据类型，前端：js、后端：api接口 */
    private String targetKey;

    /** 阈值类型 */
    private String thresholdType;

    /** 阈值 */
    private java.math.BigDecimal thresholdValue;

    private Integer checkNumber;

    /** 检查周期：m 分 h 小时 d 天 */
    private String checkCycle;

    /** 通知方式： 站点、钉钉、短信、电话 */
    private String noticeMethod;

    /** 通知方式配置，json */
    private String noticeConfig;

    /** 用户id，多个逗号隔开 */
    private String noticeUsers;

    /** 信息模板 */
    private String msgTemplate;

    /** 启用状态 */
    private Integer enableStatus;

    /** 创建时间 */
    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;

}
