package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.entity.IndexDateUnit;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 各通知渠道共用的告警内容。
 */
final class AlertContent {

    private AlertContent() {
    }

    static String frequency(AlerterRule rule, String hitCount) {
        return rule.getCheckNumber() + IndexDateUnit.getMsg(rule.getCheckCycle()) + hitCount + "次";
    }

    static Map<String, Object> fields(AlerterRule rule, String hitCount, String lastTid) {
        Map<String, Object> fields = new LinkedHashMap<>();
        fields.put("name", rule.getAlerterName());
        fields.put("app", rule.getAppName());
        fields.put("api", rule.getTargetKey());
        fields.put("frequency", frequency(rule, hitCount));
        fields.put("hitCount", hitCount);
        fields.put("lastTid", lastTid);
        return fields;
    }

    static String text(AlerterRule rule, String hitCount, String lastTid) {
        return "名称：" + rule.getAlerterName()
                + "\n应用：" + rule.getAppName()
                + "\n接口：" + rule.getTargetKey()
                + "\n频次：" + frequency(rule, hitCount)
                + "\n最近Tid：" + lastTid;
    }
}
