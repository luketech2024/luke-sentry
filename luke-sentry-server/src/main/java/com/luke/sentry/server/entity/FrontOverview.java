package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

/**
 * 前端数据概览
 */
@Data
public class FrontOverview implements Serializable {

    private String indexItem; // 指标项

    private String numVal; // 数值

    private String compYesterdayTrend; // 较昨日趋势

    private String symbol; // 上涨：UP， 下降：DOWN
}
