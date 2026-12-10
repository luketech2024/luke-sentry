package com.luke.sentry.server.entity.resp;

import java.io.Serializable;
import java.util.Date;
import lombok.Data;

@Data
public class ResourceErrorResp implements Serializable {

    private String sourceUrl;

    private long errorNum;

    private long peopleNum;

    private long pageNum;
}
