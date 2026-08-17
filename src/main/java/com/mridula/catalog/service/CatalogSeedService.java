package com.mridula.catalog.service;

import com.mridula.catalog.domain.CatalogItem;
import com.mridula.catalog.domain.CatalogType;
import com.mridula.catalog.redis.RedisKeys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CatalogSeedService {

    private final StringRedisTemplate redis;
    private final int movies;
    private final int series;
    private final int channels;

    public CatalogSeedService(
            StringRedisTemplate redis,
            @Value("${app.catalog.movies}") int movies,
            @Value("${app.catalog.series}") int series,
            @Value("${app.catalog.channels}") int channels
    ) {
        this.redis = redis;
        this.movies = movies;
        this.series = series;
        this.channels = channels;
    }

    public void seedIfEmpty() {
        Boolean alreadySeeded = redis.hasKey(RedisKeys.seededFlag());
        if (Boolean.TRUE.equals(alreadySeeded)) {
            return;
        }
        seed();
    }

    public Map<String, Integer> seed() {
        var connectionFactory = redis.getConnectionFactory();
        if (connectionFactory == null) {
            throw new IllegalStateException("Redis connection factory is not configured");
        }
        try (var connection = connectionFactory.getConnection()) {
            connection.serverCommands().flushDb();
        }

        int movieCount = seedType(CatalogType.MOVIES, movies, "Movie");
        int seriesCount = seedType(CatalogType.SERIES, series, "Series");
        int channelCount = seedType(CatalogType.CHANNELS, channels, "Channel");

        redis.opsForValue().set(RedisKeys.seededFlag(), Instant.now().toString());

        Map<String, Integer> result = new LinkedHashMap<>();
        result.put("movies", movieCount);
        result.put("series", seriesCount);
        result.put("channels", channelCount);
        return result;
    }

    private int seedType(CatalogType type, int count, String titlePrefix) {
        List<String> ids = new ArrayList<>(count);
        long now = Instant.now().toEpochMilli();

        for (int i = 0; i < count; i++) {
            String id = type.name().toLowerCase() + "-" + (i + 1);
            long publishedAt = now - (i * 60_000L);
            CatalogItem item = new CatalogItem(id, titlePrefix + " " + (i + 1), type, publishedAt);

            redis.opsForHash().putAll(RedisKeys.itemKey(id), toHash(item));
            redis.opsForZSet().add(RedisKeys.zsetKey(type), id, publishedAt);
            ids.add(id);
        }

        redis.opsForList().rightPushAll(RedisKeys.listKey(type), ids);
        return count;
    }

    private Map<String, String> toHash(CatalogItem item) {
        Map<String, String> hash = new LinkedHashMap<>();
        hash.put("id", item.id());
        hash.put("title", item.title());
        hash.put("type", item.type().name());
        hash.put("publishedAt", String.valueOf(item.publishedAt()));
        return hash;
    }
}
