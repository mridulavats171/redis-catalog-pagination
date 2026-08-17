package com.mridula.catalog.redis;

import com.mridula.catalog.domain.CatalogType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RedisKeysTest {

    @Test
    void keysStayNamespacedByType() {
        assertEquals("catalog:list:movies", RedisKeys.listKey(CatalogType.MOVIES));
        assertEquals("catalog:zset:series", RedisKeys.zsetKey(CatalogType.SERIES));
        assertEquals("catalog:item:movie-1", RedisKeys.itemKey("movie-1"));
    }
}
