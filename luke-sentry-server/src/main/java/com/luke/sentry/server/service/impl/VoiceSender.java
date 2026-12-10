package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.config.NoticeProperties;
import org.springframework.stereotype.Component;

/**
 * 电话语音通知，经 luke-sentry.notice.voice.url 网关发送。
 */
@Component
public class VoiceSender extends GatewaySender {

    @Override
    protected NoticeProperties.Gateway gateway() {
        return noticeProperties.getVoice();
    }

    @Override
    protected String channelName() {
        return "语音";
    }
}
