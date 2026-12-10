package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import java.util.List;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ApiPercentileReq implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

    @NotEmpty(message = "指定日期不能为空")
    private String date;

    @NotEmpty(message = "接口名不能为空")
    private String apiName;

    private List<Integer> percentileList;
}
