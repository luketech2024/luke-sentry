package com.luke.sentry.server.service.impl;

import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.alibaba.fastjson.JSON;
import com.luke.sentry.server.config.NoticeProperties;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.Map;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 通用 Webhook：向告警规则中配置的地址（noticeConfig）POST JSON，便于对接任意 IM、工单或自建系统。
 *
 * <pre>
 * {"title":"...","content":"...","name":"...","app":"...","api":"...","frequency":"...",
 *  "hitCount":"...","lastTid":"...","phoneNumbers":["..."]}
 * </pre>
 * 规则配置了自定义消息模板（msgTemplate）时，content 使用该模板。
 */
@Slf4j
@Component
public class WebhookSender implements Sender {

    private static final int TIMEOUT_MS = 10000;

    @Autowired
    private UserService userService;

    @Autowired
    private NoticeProperties noticeProperties;

    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        String url = rule.getNoticeConfig();
        if (StringUtils.isBlank(url)) {
            log.warn("Webhook 通知失败，告警规则未配置地址：{}", rule.getAlerterName());
            return false;
        }
        Map<String, Object> body = AlertContent.fields(rule, hitCount, lastTid);
        body.put("title", noticeProperties.getTitle());
        body.put("content", StringUtils.isNotBlank(rule.getMsgTemplate())
                ? rule.getMsgTemplate()
                : AlertContent.text(rule, hitCount, lastTid));
        if (StringUtils.isNotBlank(rule.getNoticeUsers())) {
            body.put("phoneNumbers", userService.getUserPhone(rule.getNoticeUsers()));
        }
        try (HttpResponse response = HttpRequest.post(url).body(JSON.toJSONString(body)).timeout(TIMEOUT_MS).execute()) {
            if (response.isOk()) {
                return true;
            }
            log.warn("Webhook 通知失败，HTTP {}，响应：{}", response.getStatus(), response.body());
        } catch (Exception e) {
            log.error("Webhook 通知异常", e);
        }
        return false;
    }
}
