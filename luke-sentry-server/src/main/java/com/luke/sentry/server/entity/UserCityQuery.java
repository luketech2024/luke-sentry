package com.luke.sentry.server.entity;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserCityQuery implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @NotEmpty(message = "指定日期不能为空")
    private String date;
}
