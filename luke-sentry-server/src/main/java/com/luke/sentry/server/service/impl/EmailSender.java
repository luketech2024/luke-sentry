package com.luke.sentry.server.service.impl;

import cn.hutool.core.util.EscapeUtil;
import cn.hutool.extra.mail.MailAccount;
import cn.hutool.extra.mail.MailUtil;
import com.luke.sentry.server.config.NoticeProperties;
import com.luke.sentry.server.service.Sender;
import com.luke.sentry.storage.entity.AlerterRule;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * 邮件通知。SMTP 通过 luke-sentry.notice.email.* 配置，收件人取告警规则中的 noticeConfig（逗号分隔）。
 */
@Slf4j
@Component
public class EmailSender implements Sender {

    private static final String[][] FIELD_LABELS = {
            {"name", "名称"}, {"app", "应用"}, {"api", "接口"}, {"frequency", "频次"}, {"lastTid", "最近Tid"}};

    @Autowired
    private NoticeProperties noticeProperties;

    private volatile MailAccount mailAccount;

    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        MailAccount account = mailAccount();
        if (account == null) {
            log.warn("邮件通知未配置 SMTP（luke-sentry.notice.email.host/username），告警：{}", rule.getAlerterName());
            return false;
        }
        if (StringUtils.isBlank(rule.getNoticeConfig())) {
            log.warn("邮件通知失败，告警规则未配置收件人：{}", rule.getAlerterName());
            return false;
        }
        List<String> users = Arrays.stream(rule.getNoticeConfig().split(","))
                .map(String::trim).filter(StringUtils::isNotBlank).collect(Collectors.toList());
        try {
            MailUtil.send(account, users, "【" + noticeProperties.getTitle() + "】" + rule.getAlerterName(),
                    html(AlertContent.fields(rule, hitCount, lastTid)), true);
            return true;
        } catch (Exception e) {
            log.error("邮件通知异常，告警：{}", rule.getAlerterName(), e);
            return false;
        }
    }

    private String html(Map<String, Object> fields) {
        StringBuilder sb = new StringBuilder("<html><body style=\"font-family:sans-serif;font-size:14px;\">");
        sb.append("<h3>").append(EscapeUtil.escapeHtml4(noticeProperties.getTitle())).append("</h3><ul>");
        for (String[] f : FIELD_LABELS) {
            Object v = fields.get(f[0]);
            sb.append("<li>").append(f[1]).append("：").append(EscapeUtil.escapeHtml4(String.valueOf(v))).append("</li>");
        }
        sb.append("</ul>");
        if (StringUtils.isNotBlank(noticeProperties.getConsoleUrl())) {
            sb.append("<p><a href=\"").append(noticeProperties.getConsoleUrl()).append("\">打开控制台</a></p>");
        }
        return sb.append("</body></html>").toString();
    }

    private MailAccount mailAccount() {
        if (mailAccount == null) {
            NoticeProperties.Email cfg = noticeProperties.getEmail();
            if (StringUtils.isAnyBlank(cfg.getHost(), cfg.getUsername())) {
                return null;
            }
            MailAccount account = new MailAccount();
            account.setHost(cfg.getHost());
            account.setPort(cfg.getPort());
            account.setAuth(true);
            account.setSslEnable(cfg.isSsl());
            account.setUser(cfg.getUsername());
            account.setPass(cfg.getPassword());
            account.setFrom(StringUtils.defaultIfBlank(cfg.getFrom(), cfg.getUsername()));
            mailAccount = account;
        }
        return mailAccount;
    }
}
