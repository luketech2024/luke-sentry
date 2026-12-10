package com.luke.sentry.server.entity;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserDetailQuery implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    /**
     * 用户编号
     */
    @Query(alias = "customerKey", condition = SqlCondition.eq)
    private String customerKey;

    /**
     * 开始时间
     */
    @Query(alias = "time", condition = SqlCondition.ge)
    private String beginDateTime;

    /**
     * 结束时间
     */
    @Query(alias = "time", condition = SqlCondition.lt)
    private String endDateTime;

    private String agentType = "*";
}
