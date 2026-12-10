package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class ApiInvokerErrorResp implements Serializable {

    private String httpUrl;

    private long errorNum;

    private long peopleNum;

    private Date time;
}
