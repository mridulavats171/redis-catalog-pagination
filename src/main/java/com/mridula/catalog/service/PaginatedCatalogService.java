package com.mridula.catalog.service;

import com.mridula.catalog.domain.CatalogItem;
import com.mridula.catalog.domain.CatalogType;
import com.mridula.catalog.dto.PageResponse;
import com.mridula.catalog.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * Production-style fix: Redis Sorted Set holds IDs by publishedAt.
 * ZREVRANGE returns only the requested window — nothing extra is loaded.
 */
@Service
public class PaginatedCatalogService {

    private static final String NOTE =
            "Reads only the requested page from a Redis Sorted Set (ZREVRANGE).";

    private final StringRedisTemplate redis;
    private final CatalogItemMapper mapper;

    public PaginatedCatalogService(StringRedisTemplate redis, CatalogItemMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public PageResponse page(CatalogType type, int page, int size) {
        long started = System.nanoTime();
        String key = RedisKeys.zsetKey(type);

        Long total = redis.opsForZSet().zCard(key);
        long safeTotal = total == null ? 0 : total;

        long start = (long) page * size;
        long end = start + size - 1;
        Set<String> idSet = redis.opsForZSet().reverseRange(key, start, end);
        List<String> ids = idSet == null ? List.of() : new ArrayList<>(idSet);
        List<CatalogItem> items = mapper.loadItems(ids);

        return new PageResponse(
                "SORTED_SET_PAGE",
                type,
                page,
                size,
                safeTotal,
                elapsedMs(started),
                NOTE,
                items
        );
    }

    private long elapsedMs(long startedNanos) {
        return (System.nanoTime() - startedNanos) / 1_000_000;
    }
}
