package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class FrontOverviewReq implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

    @NotEmpty(message = "指定日期不能为空")
    private String date;
}
