package com.luke.sentry.storage.handle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.luke.sentry.common.db.ConditionFilter;
import com.luke.sentry.common.db.SqlCondition;
import java.util.Arrays;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class WrapperBuilderTest {

    @Test
    void valuesAreBoundAsParameters() {
        QueryWrapper<Object> wrapper = WrapperBuilder.build(Arrays.asList(
                new ConditionFilter("user_id", SqlCondition.eq, 7),
                new ConditionFilter("app_name", SqlCondition.eq, "x' OR '1'='1")));
        String sql = wrapper.getSqlSegment();
        assertTrue(sql.contains("user_id ="), sql);
        assertTrue(sql.contains("app_name ="), sql);
        assertFalse(sql.contains("OR '1'='1"), "value must not be inlined: " + sql);
        assertEquals(2, wrapper.getParamNameValuePairs().size());
    }

    @Test
    void nullValuesAndEmptyInAreIgnored() {
        QueryWrapper<Object> wrapper = WrapperBuilder.build(Arrays.asList(
                new ConditionFilter("user_id", SqlCondition.eq, null),
                new ConditionFilter("event_type", SqlCondition.in, Collections.emptyList())));
        assertEquals("", wrapper.getSqlSegment());
    }
}
