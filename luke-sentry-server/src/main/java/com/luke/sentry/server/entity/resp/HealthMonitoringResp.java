package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import lombok.Data;

@Data
public class HealthMonitoringResp implements Serializable {

    private double healthScore;

    private double jsErrorRate;

    private double apiErrorRate;

    private double rsErrorRate;
}
