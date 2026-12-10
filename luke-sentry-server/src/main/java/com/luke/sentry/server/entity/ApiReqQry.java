package com.luke.sentry.server.entity;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class ApiReqQry implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @NotEmpty(message = "接口名称不能为空")
    private String apiName;

    @Query(condition = SqlCondition.eq)
    private String traceID;

    @Query(condition = SqlCondition.like)
    private String args;

    @Query(condition = SqlCondition.like)
    private String returnVal;

    @Query(condition = SqlCondition.eq)
    private String successed;

    @Query(condition = SqlCondition.like)
    private String failureReason;

    @Query(condition = SqlCondition.eq)
    private String ruleId;

    @Query(alias = "time", condition = SqlCondition.ge)
    private String beginTime;

    @Query(alias = "time", condition = SqlCondition.lt)
    private String endTime;

    private int page;

    private int pageSize;
}
