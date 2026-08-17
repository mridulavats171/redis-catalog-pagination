# Design: list slice vs sorted-set page

Public reconstruction of a catalog listing bottleneck. Names, URLs, and numbers below are **demo-only**.

## Before — Redis LIST

```
LIST  catalog:list:movies     → [movie-1, movie-2, ... movie-3000]
HASH  catalog:item:movie-1    → title, type, publishedAt
```

To return page 0 of size 20:

1. `LRANGE catalog:list:movies 0 -1`  → **3000 IDs**
2. Java `subList(0, 20)`
3. `HGETALL` for 20 items

Adding EPG (or any extra mapping) made step 1 + in-memory work worse. The API looked paginated; Redis was not.

## After — Redis Sorted Set

```
ZSET  catalog:zset:movies     score=publishedAt  member=movieId
HASH  catalog:item:movie-1    → title, type, publishedAt
```

To return the same page (newest first):

1. `ZCARD catalog:zset:movies` → total
2. `ZREVRANGE catalog:zset:movies 0 19` → **20 IDs**
3. `HGETALL` for those 20 items

Redis does the windowing. Java never sees the other 2980 IDs.

## Why a sorted set

| Need | Why ZSET |
|------|----------|
| Stable pagination | Rank by score (`publishedAt`) |
| Newest first | `ZREVRANGE` |
| Cheap total count | `ZCARD` |
| Category isolation | one key per type (`movies` / `series` / `channels`) |

A LIST can `LRANGE 0 19` for the first page, but inserting by recency in the middle of a huge LIST is awkward. Scores make “latest content” a first-class query.

## What was *not* copied

- No production package names
- No real titles, M3U URLs, or EPG XML
- No cloud Redis hostnames or passwords
- No org / tenant IDs

Only the **data-structure lesson** is the same.
