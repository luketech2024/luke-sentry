package com.luke.sentry.server.service;

import com.luke.sentry.storage.entity.AlerterRule;

public interface Sender {

    boolean sent(String hitCount, AlerterRule rule, String lastTid);
}
