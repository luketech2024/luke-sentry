package com.luke.sentry.server.invoker;

@FunctionalInterface
public interface Result<T> {

    T getValue();
}
