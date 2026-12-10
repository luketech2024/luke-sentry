package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class QueryCustomEventReq {

    @Query(alias = "user_id", condition = SqlCondition.eq)
    private Integer userId;
    
    @NotBlank(message = "应用名称")
    @Query(alias = "app_name", condition = SqlCondition.eq)
    private String appName;

}
