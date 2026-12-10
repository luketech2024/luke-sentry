package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import java.util.List;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class CustomEventComplexReq extends CustomEventTypeReq implements Serializable {

    /**
     * 为空查询所有事件类型
     */
    @Query(alias = "eventType", condition = SqlCondition.in)
    private List<String> eventType;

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

    private int page;

    private int pageSize;
}
