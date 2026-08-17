package com.mridula.catalog.dto;

public record CompareResponse(
        PageResponse naive,
        PageResponse paginated,
        long speedupTimes
) {
}
