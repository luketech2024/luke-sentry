package com.luke.sentry.server.service.common;

import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.storage.handle.WrapperBuilder;
import java.util.List;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.luke.sentry.storage.entity.CustomEvent;
import com.luke.sentry.storage.repository.mapper.CustomEventMapper;
import org.springframework.stereotype.Component;

@Component
public class CustomEventService extends ServiceImpl<CustomEventMapper, CustomEvent> {

    /**
     * 按 @Query 注解解析出的条件查询
     */
    public List<CustomEvent> list(List<ConditionFilter> filters) {
        return list(WrapperBuilder.<CustomEvent>build(filters));
    }
}
