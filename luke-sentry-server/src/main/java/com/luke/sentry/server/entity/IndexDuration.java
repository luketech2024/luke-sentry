package com.luke.sentry.server.entity;

import java.io.Serializable;
import java.util.Date;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

/**
 * 时间周期
 */
@Data
public class IndexDuration implements Serializable {

    /**
     * 开始时间
     */
    @NotNull(message = "开始时间不能为空")
    private String beginDate;

    /**
     * 结束时间
     */
    @NotNull(message = "结束时间不能为空")
    private String endDate;

    /**
     * 数值
     */
    @Min(value = 1, message = "时间数据不能小于1")
    private int num;

    /**
     * m: 分钟，h: 小时，d: 天
     */
    private IndexDateUnit unit;

}
