package com.mridula.catalog.controller;

import com.mridula.catalog.domain.CatalogType;
import com.mridula.catalog.dto.CompareResponse;
import com.mridula.catalog.dto.PageResponse;
import com.mridula.catalog.service.CatalogSeedService;
import com.mridula.catalog.service.NaiveCatalogService;
import com.mridula.catalog.service.PaginatedCatalogService;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@Validated
@RestController
@RequestMapping("/catalog")
public class CatalogController {

    private final NaiveCatalogService naiveCatalogService;
    private final PaginatedCatalogService paginatedCatalogService;
    private final CatalogSeedService catalogSeedService;

    public CatalogController(
            NaiveCatalogService naiveCatalogService,
            PaginatedCatalogService paginatedCatalogService,
            CatalogSeedService catalogSeedService
    ) {
        this.naiveCatalogService = naiveCatalogService;
        this.paginatedCatalogService = paginatedCatalogService;
        this.catalogSeedService = catalogSeedService;
    }

    @GetMapping("/naive")
    public PageResponse naive(
            @RequestParam CatalogType type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return naiveCatalogService.page(type, page, size);
    }

    @GetMapping("/paginated")
    public PageResponse paginated(
            @RequestParam CatalogType type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        return paginatedCatalogService.page(type, page, size);
    }

    @GetMapping("/compare")
    public CompareResponse compare(
            @RequestParam CatalogType type,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "20") @Min(1) @Max(100) int size
    ) {
        PageResponse naive = naiveCatalogService.page(type, page, size);
        PageResponse paginated = paginatedCatalogService.page(type, page, size);
        long speedup = naive.durationMs() == 0 ? 1 : Math.max(1, naive.durationMs() / Math.max(1, paginated.durationMs()));
        return new CompareResponse(naive, paginated, speedup);
    }

    @PostMapping("/seed")
    public Map<String, Integer> reseed() {
        return catalogSeedService.seed();
    }
}
