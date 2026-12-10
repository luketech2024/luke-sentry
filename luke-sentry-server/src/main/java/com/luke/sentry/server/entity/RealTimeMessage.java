package com.luke.sentry.server.entity;

import java.io.Serializable;
import java.util.List;
import lombok.Data;

@Data
public class RealTimeMessage implements Serializable {

    /**
     * 消息列表
     */
    private List<NoticeMessage> msgList;

    /**
     * 标志位
     */
    private String offSet;
}
