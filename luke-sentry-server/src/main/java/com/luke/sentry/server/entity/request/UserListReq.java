package com.luke.sentry.server.entity.request;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import java.io.Serializable;
import javax.validation.constraints.NotEmpty;
import lombok.Data;

@Data
public class UserListReq implements Serializable {

    /**
     * 应用名称
     */
    @NotEmpty(message = "应用名称不能为空")
    private String appName;

    /**
     * 用户编号
     */
    @Query(alias = "userId", condition = SqlCondition.eq)
    private String userId;

    @Query(alias = "customerKey", condition = SqlCondition.eq)
    private String customerKey;

    /**
     * ip 查询
     */
    @Query(condition = SqlCondition.eq)
    private String monitorIp;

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

    /**
     * 页数
     */
    private int page;

    /**
     * 页码
     */
    private int pageSize;
}
