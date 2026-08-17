# Redis Catalog Pagination

A sanitized **case study** of a real OTT catalog bottleneck: adding pagination in Java does not help if Redis still returns **every ID** in a list.

This repo rebuilds the idea with **fake data only** — no client names, no production keys, no private streams.

[![Java](https://img.shields.io/badge/Java-17-orange?style=flat-square&logo=openjdk&logoColor=white)]()
[![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3-6DB33F?style=flat-square&logo=spring-boot&logoColor=white)]()
[![Redis](https://img.shields.io/badge/Redis-7-DC382D?style=flat-square&logo=redis&logoColor=white)]()

---

## Problem

An OTT-style catalog API listed **thousands of movies, series, and live channels**. That was slow but usable. After adding **EPG (program guide) data** mapped onto hundreds of channels, listing endpoints got much worse.

The first idea was pagination on the API. It failed:

- Redis stored full catalogs as **LISTs** (`LRANGE 0 -1`)
- Java still pulled **all IDs**, then sliced 20 items in memory
- Extra mapping work (EPG, categories) made that even more expensive

**Pagination on top of the wrong data structure does not reduce Redis reads.**

## Fix

Store catalog IDs in a **Sorted Set** scored by `publishedAt`. Fetch one page with `ZREVRANGE start end`. Load only those item hashes.

| Approach | Redis command | What Java receives |
|----------|---------------|--------------------|
| Naive | `LRANGE key 0 -1` | All IDs (thousands) |
| Optimized | `ZREVRANGE key 0 19` | Only 20 IDs |

**Result in production (order of magnitude):** listing latency dropped from **seconds to milliseconds**. This demo times both strategies locally so you can see the same pattern.

Full key layout: [docs/design.md](docs/design.md)

---

## Architecture

```mermaid
flowchart LR
    Client --> API[Catalog API]
    API --> Naive[Naive path<br/>LIST + Java slice]
    API --> Fast[Paginated path<br/>ZSET page]
    Naive --> Redis[(Redis)]
    Fast --> Redis
```

On startup the app seeds:

- **3000** movies
- **1500** series
- **800** channels

Each item is a Redis HASH. IDs live in both a LIST (naive) and a ZSET (paginated) so both endpoints can be compared fairly.

---

## Tech

- Java 17 · Spring Boot 3.3 · Spring Data Redis (Lettuce)
- Redis 7 via Docker Compose
- Fake catalog data only

---

## Run locally

**Prerequisites:** Java 17, Maven, Docker

```bash
docker compose up -d
mvn spring-boot:run
```

Redis: `localhost:6379` · API: `http://localhost:8080`

### Try it

```bash
# Slow path — download the whole list, then slice
curl "http://localhost:8080/catalog/naive?type=MOVIES&page=0&size=20"

# Fast path — Redis returns only this page
curl "http://localhost:8080/catalog/paginated?type=MOVIES&page=0&size=20"

# Side-by-side timings
curl "http://localhost:8080/catalog/compare?type=MOVIES&page=0&size=20"
```

`type` must be `MOVIES`, `SERIES`, or `CHANNELS`.

Reseed:

```bash
curl -X POST http://localhost:8080/catalog/seed
```

Look at `durationMs` on naive vs paginated. Naive should grow with catalog size; paginated stays flat for page size 20.

---

## API

| Method | Path | What it proves |
|--------|------|----------------|
| `GET` | `/catalog/naive?type=&page=&size=` | Original bottleneck |
| `GET` | `/catalog/paginated?type=&page=&size=` | Sorted-set pagination |
| `GET` | `/catalog/compare?type=&page=&size=` | Same page, both strategies |
| `POST` | `/catalog/seed` | Rebuild fake data |
| `GET` | `/actuator/health` | App + Redis health |

---

## What this demonstrates

- Choosing Redis **data structures** for the access pattern (range page vs full dump)
- Why application-level pagination can still be **O(n)**
- Measuring before/after instead of guessing
- A **sanitized** recreation of production thinking without shipping client code

---

## Author

**Mridula Vats** — Java Backend Developer

This is a portfolio reconstruction of a production pagination problem. It is not affiliated with any employer or product.

[LinkedIn](https://linkedin.com/in/mridula-vats-5b1322192) · [GitHub](https://github.com/mridulavats171)
