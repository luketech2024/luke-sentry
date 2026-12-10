package com.luke.sentry.server.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.server.config.NoticeProperties;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

/**
 * 短信 / 语音通知基类：把告警内容 POST 到可配置的 HTTP 网关，由网关对接具体的短信或语音服务商。
 */
@Slf4j
abstract class GatewaySender implements Sender {

    @Autowired
    protected NoticeProperties noticeProperties;

    @Autowired
    private UserService userService;

    protected abstract NoticeProperties.Gateway gateway();

    protected abstract String channelName();

    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        NoticeProperties.Gateway gateway = gateway();
        if (StringUtils.isBlank(gateway.getUrl())) {
            log.warn("{}通知未配置网关地址（luke-sentry.notice.{}.url），告警：{}", channelName(), channelKey(), rule.getAlerterName());
            return false;
        }
        List<String> phones = userService.getUserPhone(rule.getNoticeUsers());
        if (phones == null || phones.isEmpty()) {
            log.warn("{}通知失败，通知人手机号为空，告警：{}", channelName(), rule.getAlerterName());
            return false;
        }
        Map<String, Object> body = new HashMap<>();
        body.put("phoneNumbers", phones);
        body.put("title", noticeProperties.getTitle());
        body.put("content", noticeProperties.getTitle() + "\n" + AlertContent.text(rule, hitCount, lastTid));
        body.put("params", AlertContent.fields(rule, hitCount, lastTid));
        try {
            HttpRequest request = HttpRequest.post(gateway.getUrl()).body(JSON.toJSONString(body)).timeout(gateway.getTimeoutMs());
            if (StringUtils.isNotBlank(gateway.getAuthorization())) {
                request.header("Authorization", gateway.getAuthorization());
            }
            try (HttpResponse response = request.execute()) {
                if (response.isOk()) {
                    return true;
                }
                log.warn("{}通知失败，HTTP {}，响应：{}", channelName(), response.getStatus(), response.body());
            }
        } catch (Exception e) {
            log.error("{}通知异常", channelName(), e);
        }
        return false;
    }

    private String channelKey() {
        return this instanceof VoiceSender ? "voice" : "sms";
    }
}
