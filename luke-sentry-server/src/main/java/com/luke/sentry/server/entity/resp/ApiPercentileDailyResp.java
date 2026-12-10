package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import lombok.Data;

@Data
public class ApiPercentileDailyResp implements Serializable {

    private String date;
    
    private String p50;
    
    private String p75;
    
    private String p90;
    
    private String p95;
    
    private String p99;
} 