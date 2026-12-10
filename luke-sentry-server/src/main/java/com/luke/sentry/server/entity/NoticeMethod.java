package com.luke.sentry.server.entity;

import com.luke.sentry.server.service.Sender;
import com.luke.sentry.server.service.impl.*;

public enum NoticeMethod {
    WEB_SITE("站内", WebSiteSender.class),
    DING_TALK("钉钉", DingTalkSender.class),
    SMS("短信", SmsSender.class),
    VOICE("电话语音", VoiceSender.class),
    EMAIL("邮件", EmailSender.class),
    WECHAT("企业微信", WeChatSender.class),
    WEBHOOK("Webhook", WebhookSender.class)
    ;
    /**
     * 错误描述
     */
    private String msg;

    private Class<? extends Sender> senderCls;

    NoticeMethod(String msg, Class<? extends Sender> cls) {
        this.senderCls = cls;
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }

    public Class<? extends Sender> getSenderCls() {
        return senderCls;
    }
}
