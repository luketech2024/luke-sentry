package com.luke.sentry.server.service;

import com.luke.sentry.server.entity.UserIdInfo;
import java.util.List;

public interface CollectService<T> {

    void submit(T entity);

    void batchSubmit(List<T> entityList);

    boolean userSupple(UserIdInfo userIdInfo);

}
