package com.luke.sentry.server.entity;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ApiTraceQry implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @NotEmpty(message = "接口名称不能为空")
    private String apiName;

    @NotEmpty(message = "指定日期不能为空")
    private String date;

    @Query(condition = SqlCondition.eq)
    private String traceID;
}
