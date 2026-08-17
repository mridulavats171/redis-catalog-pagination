package com.mridula.catalog.service;

import com.mridula.catalog.domain.CatalogItem;
import com.mridula.catalog.domain.CatalogType;
import com.mridula.catalog.redis.RedisKeys;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
public class CatalogItemMapper {

    private final StringRedisTemplate redis;

    public CatalogItemMapper(StringRedisTemplate redis) {
        this.redis = redis;
    }

    public List<CatalogItem> loadItems(List<String> ids) {
        return ids.stream()
                .map(this::loadItem)
                .filter(Objects::nonNull)
                .toList();
    }

    public CatalogItem loadItem(String id) {
        Map<Object, Object> raw = redis.opsForHash().entries(RedisKeys.itemKey(id));
        if (raw.isEmpty()) {
            return null;
        }
        return new CatalogItem(
                String.valueOf(raw.get("id")),
                String.valueOf(raw.get("title")),
                CatalogType.valueOf(String.valueOf(raw.get("type"))),
                Long.parseLong(String.valueOf(raw.get("publishedAt")))
        );
    }
}
