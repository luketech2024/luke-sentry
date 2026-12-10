package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class  AppRealTimeQry implements Serializable {

    private String appName;

    private String orderBy;

}
