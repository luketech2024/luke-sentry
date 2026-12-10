package com.luke.sentry.server.service.impl;

import cn.hutool.http.HttpUtil;
import com.luke.sentry.server.entity.IndexDateUnit;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.server.service.common.UserService;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.List;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class DingTalkSender implements Sender {

    @Autowired
    private UserService userService;

    private static final String body_temp = "{\"msgtype\": \"markdown\",\"markdown\": {\"title\":\"luke-sentry 告警\",\"text\":\"#### luke-sentry 告警 \n - 名称：%s \n - 应用：%s  \n - 接口：%s \n - 频次: %s \n - 最近Tid：%s \n <br> %s\"}, \"at\":{\"atMobiles\":[%s],\"isAtAll\":false}}";

    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        String url = rule.getNoticeConfig();
        List<String> userPhone = userService.getUserPhone(rule.getNoticeUsers());
        String atText = userPhone.stream().collect(Collectors.joining(" @", " @", " "));
        String atUser = userPhone.stream().collect(Collectors.joining("\",\"", "\"", "\""));
        String body = String.format(body_temp, rule.getAlerterName(), rule.getAppName(), rule.getTargetKey(), rule.getCheckNumber() + IndexDateUnit.getMsg(rule.getCheckCycle()) + hitCount + "次", lastTid, atText, atUser);
        HttpUtil.post(url, body);
        return true;
    }
}
