# Architecture

## High-level flow

```
User opens a supported app (Instagram, YouTube, Chrome, ...)
        │
        ▼
AssistantService (foreground service)
  ├─ UsageStatsManager → foreground package
  ├─ checks enabled profiles in SharedPreferences
  ├─ shows draggable overlay bubble
  ├─ opens recommendation panel (first time per app)
  └─ calls RecommendationRepository
        │
        ▼
RecommendationRepository (Retrofit)
  ├─ GET /api/v1/recommendations?package_name=...&domains=...&difficulty=...
  └─ on failure → bundled offline SampleData
        │
        ▼
FastAPI backend
  ├─ resolve_context(package_name) → app category + default domains
  ├─ SearchIndex.hybrid(query) → BM25 + hashed embeddings
  ├─ ranking.rank(...) → weighted personalization
  ├─ ranking.mmr_select(...) → diversity
  └─ response
        │
        ▼
Overlay panel renders recommendations; tap to open URL
        │
        ▼
POST /api/v1/recommendations/feedback (optional)
  └─ updates user_interest weights
```

## Android components

| Component | File | Responsibility |
|-----------|------|----------------|
| Dashboard / feed | `ui/NexusRoot.kt` | Compose UI, permissions, profiles, API URL |
| Overlay + service | `service/AssistantService.kt` | Foreground service, bubble, panel, polling |
| App detection | `service/ForegroundDetector.kt` | Latest resumed package from `UsageEvents` |
| Networking | `data/RecommendationRepository.kt` | Retrofit + offline fallback |
| Preferences | `data/Preferences.kt` | API URL, domains, enabled packages |
| Permissions | `util/PermissionUtils.kt` | Usage access, overlay, notifications |

Design notes:

- One service owns both detection and overlay, avoiding two foreground services.
- Poll every 20 seconds (screen-on usage), not continuously.
- Bubble is draggable; taps toggle the panel.
- Panel auto-opens once per app session, then stays user-controlled.
- `FLAG_NOT_FOCUSABLE` keeps the underlying app interactive.

## Backend components

| Component | File | Responsibility |
|-----------|------|----------------|
| App + lifespan | `app/main.py` | DB init, seed, index reload, routers |
| Models | `app/models.py` | Content, interests, events, saved items |
| Retrieval | `app/services/search.py` | BM25 + hashed embeddings + hybrid |
| Ranking | `app/services/ranking.py` | Weighted score + MMR |
| Orchestration | `app/services/recommender.py` | Context → retrieve → rank → MMR |
| Routers | `app/routers/*.py` | Recommendations, search, feedback, users |

## Ranking formula

```
S(d) = 0.30·R + 0.20·I + 0.15·F + 0.15·Q + 0.10·D + 0.10·N
```

- R: hybrid retrieval relevance
- I: user interest weight for the item domain
- F: recency (≈2 year half-life)
- Q: editorial quality score
- D: difficulty match
- N: novelty (penalizes previously read/dismissed items)

Hybrid retrieval:

```
score = α · normalize(BM25) + (1 − α) · normalize(cosine)
α = 0.45
```

## Data flow for feedback

Positive actions (`interested`, `save`, `read`, `completed`) add +0.05 to the
domain weight. Negative actions (`dismiss`, `not_interested`, `hide`,
`too_advanced`, `too_basic`) subtract 0.05. Weights clamp to [0, 1].

## Scaling path

- Replace hashed embeddings with BGE/E5 + pgvector.
- Add Elasticsearch/OpenSearch if lexical query volume grows.
- Move ingestion to Celery/Dramatiq workers.
- Add LangGraph only for multi-step explanation/research tasks.
- Introduce JWT auth before multi-user deployment.
