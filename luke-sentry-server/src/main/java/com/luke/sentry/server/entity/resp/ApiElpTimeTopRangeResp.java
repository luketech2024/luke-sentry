package com.luke.sentry.server.entity.resp;

import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * API耗时Top统计（时间范围）响应实体
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApiElpTimeTopRangeResp implements Serializable {
    
    /**
     * 追踪ID
     */
    private String traceId;
    
    /**
     * 耗时（毫秒）
     */
    private Long elapsedTime;
    
    /**
     * 发生日期（格式：yyyy-MM-dd）
     */
    private String date;
} 