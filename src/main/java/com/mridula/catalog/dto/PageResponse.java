package com.mridula.catalog.dto;

import com.mridula.catalog.domain.CatalogItem;
import com.mridula.catalog.domain.CatalogType;

import java.util.List;

public record PageResponse(
        String strategy,
        CatalogType type,
        int page,
        int size,
        long total,
        long durationMs,
        String note,
        List<CatalogItem> items
) {
}
