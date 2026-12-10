package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import java.util.HashMap;
import java.util.Map;
import lombok.Data;

/**
 * 性能分析
 */
@Data
public class ApiInvokerAnalysisResp implements Serializable {

    private String httpUrl;

    private Map<String, Long> pageCount = new HashMap<>(); // ⻚⾯的url, 与次数

    private double meanLoad; // 平均耗时：ms

    private long happenPageNum; // 发生页面数

    private long peopleNum; // 影响人数

    private long invokeNum; // 调用次数
}
