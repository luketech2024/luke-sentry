package com.luke.sentry.server.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class TopEntity implements Serializable {

    private String name;

    private BigDecimal val;

    public TopEntity() {}
}
