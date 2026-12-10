package com.luke.sentry.storage.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

/**
 * Table: alerter_notice
 */
@TableName("alerter_notice")
@Data
public class AlerterNotice {

    /** 主键id */
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    /** 异常规则ID */
    private Integer alerterRule;

    /**
     * 标题
     */
    private String title;

    /** 消息详细 */
    private String msgInfo;

    /** 统计时间 */
    private java.util.Date checkTime;

    /** 通知方式：钉钉、短信、电话 */
    private String noticeMethod;

    /** 通知用户id，多个逗号隔开 */
    private String noticeUsers;

    /** 已读用户id，多个逗号隔开 */
    private String readUsers;

    /**
     * 标志位
     */
    private Integer offSet;

    private Integer noticeStatus;

    /** 创建时间 */
    private java.util.Date createTime;

    /** 更新时间 */
    private java.util.Date updateTime;

}
