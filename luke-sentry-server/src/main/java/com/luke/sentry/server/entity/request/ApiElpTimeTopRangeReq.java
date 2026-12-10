package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.Min;
import lombok.Data;

@Data
public class ApiElpTimeTopRangeReq implements Serializable {

    @NotEmpty(message = "应用名不能为空")
    private String appName;

    @NotEmpty(message = "接口名不能为空")
    private String apiName;
    
    @NotEmpty(message = "开始时间不能为空")
    private String startDate;
    
    @NotEmpty(message = "结束时间不能为空")
    private String endDate;
    
    @Min(value = 1, message = "topNum最小为1")
    private int topNum = 10;
} 