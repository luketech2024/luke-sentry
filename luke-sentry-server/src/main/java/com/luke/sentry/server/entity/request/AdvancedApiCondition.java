package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import lombok.Data;

/**
 * 高级查询，接口相关查询条件
 */
@Data
public class AdvancedApiCondition extends UserListReq {

    @Query(alias = "httpUrl", condition = SqlCondition.like)
    private String httpUrl; //接⼝请求地址，b64EncodeUnicode(encodeURIComponent("请求地址"))

    @Query(alias = "reqData", condition = SqlCondition.like)
    private String reqData; // 请求数据

    @Query(alias = "responseText", condition = SqlCondition.like)
    private String responseText; //响应数据

    @Query(alias = "tid", condition = SqlCondition.eq)
    private String tid;
}
