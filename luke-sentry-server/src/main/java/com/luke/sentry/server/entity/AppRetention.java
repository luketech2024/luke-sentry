package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class AppRetention implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @Min(value = 1, message = "应用数据最少保留一天")
    private int retentionDays;
}
