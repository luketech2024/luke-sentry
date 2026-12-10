package com.luke.sentry.server.entity;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class FrontBaseQuery implements Serializable {

    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    @Query(alias = "time", condition = SqlCondition.ge)
    private String beginDateTime;

    /**
     * 结束时间
     */
    @Query(alias = "time", condition = SqlCondition.lt)
    private String endDateTime;
}
