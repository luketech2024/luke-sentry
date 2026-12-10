package com.luke.sentry.server.service.impl;

import com.luke.sentry.server.service.Sender;
import com.luke.sentry.storage.entity.AlerterRule;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class WebSiteSender implements Sender {


    @Override
    public boolean sent(String hitCount, AlerterRule rule, String lastTid) {
        return true;
    }
}
