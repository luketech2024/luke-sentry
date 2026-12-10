package com.luke.sentry.server.entity.request;

import java.io.Serializable;
import javax.validation.constraints.Min;
import lombok.Data;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Data
public class NoticeQueryReq implements Serializable {

    /**
     * 读取标识: 0-未读，1-已读
     */
    @Min(value = 0, message = "读取标识不能小于0")
    private int readFlag;

    /**
     * 当前页数
     */
    private int page;

    /**
     * 每页条数
     */
    private int pageSize;
}
