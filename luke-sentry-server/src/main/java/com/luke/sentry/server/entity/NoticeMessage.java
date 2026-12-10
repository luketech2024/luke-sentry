package com.luke.sentry.server.entity;

import java.io.Serializable;
import lombok.Data;

@Data
public class NoticeMessage implements Serializable {

    /**
     * 消息编号
     */
    private String msgId;

    private String noticeTime;

    private String msgInfo;

    private String title;

    /**
     * 通知方式
     */
    private String noticeMethod;
}
