package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.io.Serializable;

@Data
public class CustomEventReq extends CustomEventTypeReq implements Serializable {

    @NotEmpty(message = "事件编码不能为空")
    @Query(alias = "eventType", condition = SqlCondition.eq)
    private String eventType;

    /**
     * 开始时间
     */
    @NotEmpty(message = "起始时间不能为空")
    @Query(alias = "time", condition = SqlCondition.ge)
    private String beginDate;

    /**
     * 结束时间
     */
    @NotEmpty(message = "结束时间不能为空")
    @Query(alias = "time", condition = SqlCondition.le)
    private String endDate;

    /**
     * 统计类型：pv uv  puv
     */
    private String statisticType = "pv";

    /**
     * 排序，正序、倒序，默认倒序
     */
    private String orderBy = SqlCondition.asc.name();
}
