package com.mridula.catalog.redis;

import com.mridula.catalog.domain.CatalogType;

public final class RedisKeys {

    private RedisKeys() {
    }

    public static String listKey(CatalogType type) {
        return "catalog:list:" + type.name().toLowerCase();
    }

    public static String zsetKey(CatalogType type) {
        return "catalog:zset:" + type.name().toLowerCase();
    }

    public static String itemKey(String id) {
        return "catalog:item:" + id;
    }

    public static String seededFlag() {
        return "catalog:seeded";
    }
}
