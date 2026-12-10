package com.luke.sentry.server.entity;

import java.io.Serializable;
import java.util.List;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import lombok.Data;


@Data
public class ExcepRuleEntity implements Serializable {

    private Integer id;

    /**
     * 规则名称
     */
    @NotEmpty(message = "规则名称不能为空")
    private String ruleName;

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名不能为空")
    private String appName;

    /** 目标key，前端：js、后端：api接口 */
    @NotEmpty(message = "目标键不能为空")
    private String targetKey;


    @NotNull(message = "条件项不能为空")
    private List<RuleItem> items;

    /**
     * 优先级
     */
    private Integer priority;

    /**
     * 状态：启用、禁用
     */
    private Integer enableStatus;

    /** 备注 */
    private String remark;
}
