package com.luke.sentry.server.invoker;

public interface Invoker<T> {

    T execute(Object args);
}
