package com.luke.sentry.storage.handle;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.luke.sentry.common.db.SqlCondition;
import com.luke.sentry.storage.annotation.Query;
import lombok.Data;
import org.junit.jupiter.api.Test;

class QueryHandlerTest {

    @Test
    void buildInfluxCondition() {
        DemoQuery qry = new DemoQuery();
        qry.setName("alice");
        qry.setAge(22);
        qry.setTime("2022-02-14 16:22:00");
        assertEquals(" WHERE \"name\" = 'alice'  AND \"age\" =22  AND \"start_time\" > '2022-02-14 16:22:00' ",
                QueryHandler.buildCondition(qry).toString());
    }

    @Test
    void nullFieldsAreSkipped() {
        DemoQuery qry = new DemoQuery();
        qry.setName("bob");
        assertEquals(" WHERE \"name\" = 'bob' ", QueryHandler.buildCondition(qry).toString());
    }

    @Data
    static class DemoQuery {
        @Query(condition = SqlCondition.eq)
        private String name;
        @Query(condition = SqlCondition.eq)
        private Integer age;
        @Query(alias = "start_time", condition = SqlCondition.gt)
        private String time;
    }
}
