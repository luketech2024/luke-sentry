package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AppInfo implements Serializable {

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    /**
     * 应用描述
     */
    @NotEmpty(message = "应用描述不能为空")
    private String appNote;

    /**
     * 应用标签
     */
    private String tags;

    /**
     * 应用终端
     */
    private String endPoint;

    /** 创建时间 */
    private java.util.Date createTime;

    private Integer retentionDays;
}
