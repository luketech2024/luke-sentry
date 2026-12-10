package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.config.NoticeProperties;
import org.springframework.stereotype.Component;

/**
 * 短信通知，经 luke-sentry.notice.sms.url 网关发送。
 */
@Component
public class SmsSender extends GatewaySender {

    @Override
    protected NoticeProperties.Gateway gateway() {
        return noticeProperties.getSms();
    }

    @Override
    protected String channelName() {
        return "短信";
    }
}
