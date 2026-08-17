package com.mridula.catalog.service;

import com.mridula.catalog.domain.CatalogItem;
import com.mridula.catalog.domain.CatalogType;
import com.mridula.catalog.dto.PageResponse;
import com.mridula.catalog.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Reproduces the original bottleneck: Redis stores the full ID list,
 * so pagination still downloads every ID and slices in Java.
 */
@Service
public class NaiveCatalogService {

    private static final String NOTE =
            "Fetches the entire Redis LIST, then slices the page in Java memory.";

    private final StringRedisTemplate redis;
    private final CatalogItemMapper mapper;

    public NaiveCatalogService(StringRedisTemplate redis, CatalogItemMapper mapper) {
        this.redis = redis;
        this.mapper = mapper;
    }

    public PageResponse page(CatalogType type, int page, int size) {
        long started = System.nanoTime();

        List<String> allIds = redis.opsForList().range(RedisKeys.listKey(type), 0, -1);
        List<String> ids = allIds == null ? List.of() : allIds;
        long total = ids.size();

        int from = Math.min(page * size, ids.size());
        int to = Math.min(from + size, ids.size());
        List<CatalogItem> items = mapper.loadItems(ids.subList(from, to));

        return new PageResponse(
                "NAIVE_LIST_SLICE",
                type,
                page,
                size,
                total,
                elapsedMs(started),
                NOTE,
                items
        );
    }

    private long elapsedMs(long startedNanos) {
        return (System.nanoTime() - startedNanos) / 1_000_000;
    }
}
