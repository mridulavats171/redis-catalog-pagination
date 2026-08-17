package com.mridula.catalog.domain;

public record CatalogItem(
        String id,
        String title,
        CatalogType type,
        long publishedAt
) {
}
