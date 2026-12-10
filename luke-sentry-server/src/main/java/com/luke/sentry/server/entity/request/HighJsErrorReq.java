package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class HighJsErrorReq implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @Query(alias = "time", condition = SqlCondition.ge)
    private String beginDateTime;

    /**
     * 结束时间
     */
    @Query(alias = "time", condition = SqlCondition.lt)
    private String endDataTime;

    /**
     * 应用版本
     */
    @Query(alias = "projectVersion", condition = SqlCondition.eq)
    private String projectVersion;
    /**
     * 排序方式，0：发送次数 1：影响人数
     */
    private int orderBy;
}
