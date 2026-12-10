package com.luke.sentry.server.invoker;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import org.junit.jupiter.api.Test;

class ApiProviderTest {

    @Test
    void exactAndWildcardLookup() {
        ApiInvoker exact = new ApiInvoker(null, null);
        ApiInvoker wildcard = new ApiInvoker(null, null);
        ApiProvider.addProvider("/test/exact", exact);
        ApiProvider.addProvider("/test/files/**", wildcard);

        assertSame(exact, ApiProvider.lookup("/test/exact"));
        assertSame(wildcard, ApiProvider.lookup("/test/files/a/b.txt"));
        assertNull(ApiProvider.lookup("/test/none"));
    }
}
