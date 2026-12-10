package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AlerterRuleEntity implements Serializable {

    private Integer id;

    /** 告警名称 */
    @NotEmpty(message = "告警规则名称不能为空")
    private String alerterName;

    /** 异常规则ID */
    @NotNull(message = "异常规则ID不能为空")
    private Integer excepRuleId;

    /** 应用名称 */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    /** 数据类型，前端：js、后端：api接口 */
    @NotEmpty(message = "接口不能为空")
    private String targetKey;

    @Min(value = 1, message = "检查间隔不能小于1")
    private Integer checkNumber;

    /** 检查周期：m 分 h 小时 d 天 */
    private IndexDateUnit checkCycle;

    /** 命中次数 */
    @Min(value = 1, message = "命中次数不能小于1")
    private Integer hitCount;

    /** 通知方式： 站点、钉钉、短信、电话 */
    private NoticeMethod noticeMethod;

    /** 通知方式配置，json */
    private String noticeConfig;

    /** 用户id，多个逗号隔开 */
    @NotEmpty(message = "通知用户不能为空")
    private String noticeUsers;
}
