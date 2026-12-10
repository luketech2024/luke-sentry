package com.luke.sentry.common.page;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import org.junit.jupiter.api.Test;

class PageResultTest {

    @Test
    void pagesRoundUp() {
        assertEquals(3, new PageResult<>(1, 10, 21).getPages());
        assertEquals(2, new PageResult<>(1, 10, 20).getPages());
        assertEquals(0, new PageResult<>(1, 10, 0).getPages());
    }

    @Test
    void zeroSizeHasNoPages() {
        assertEquals(0, new PageResult<>(1, 0, 100).getPages());
    }

    @Test
    void recordsNeverNull() {
        PageResult<String> page = new PageResult<>();
        page.setRecords(null);
        assertNotNull(page.getRecords());
    }
}
