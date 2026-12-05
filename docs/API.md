# API Reference (v0.1)

Base URL (local): `http://localhost:8000`

Interactive docs: `/docs` (Swagger UI), `/redoc`.

## Health

```http
GET /health
```

```json
{
  "status": "ok",
  "version": "0.1.0",
  "content_count": 200,
  "database": "sqlite"
}
```

## Get recommendations

```http
GET /api/v1/recommendations?package_name=com.instagram.android&domains=AI,Semiconductor&difficulty=mixed&limit=5
```

| Query | Type | Default | Notes |
|-------|------|---------|-------|
| `package_name` | string | `""` | Android package; drives context |
| `domains` | string | `""` | Comma-separated; overrides defaults |
| `difficulty` | string | `mixed` | `beginner`, `intermediate`, `advanced`, `mixed` |
| `limit` | int | `10` | 1–50 |
| `query` | string | `""` | Optional free-text topic |
| `user_id` | string | `local` | Personalization bucket |

```json
{
  "context": "social_media",
  "package_name": "com.instagram.android",
  "recommendations": [
    {
      "id": "ai-transformer-architecture-research",
      "title": "Transformer architecture — research papers",
      "description": "Research papers covering Transformer architecture in the AI domain (Transformers).",
      "domain": "AI",
      "subdomain": "Transformers",
      "difficulty": "advanced",
      "source_type": "research",
      "url": "https://arxiv.org/search/?query=Transformer%20architecture&searchtype=all",
      "published_at": "2025-04-13T00:00:00",
      "relevance_score": 0.7414,
      "reason": "AI · Transformers"
    }
  ],
  "generated_by": "hybrid_recommendation_engine",
  "model_version": "bm25+hashed-embedding+mmr-v1",
  "cached": false
}
```

## Submit app-open context (POST)

```http
POST /api/v1/context/app-open
Content-Type: application/json
```

```json
{
  "package_name": "com.google.android.youtube",
  "context_type": "app_open",
  "context_source": "app_metadata",
  "domain_preferences": ["AI", "Semiconductor"],
  "difficulty": "mixed",
  "limit": 8
}
```

Response shape matches the GET endpoint.

## Search

```http
GET /api/v1/search?q=RTL%20Verilog%20timing&limit=5
```

```json
{
  "query": "RTL Verilog timing",
  "results": [ { "id": "...", "title": "Verilog — open-source projects", "...": "..." } ],
  "took_ms": 3.12
}
```

## Feedback

```http
POST /api/v1/recommendations/feedback
```

```json
{
  "content_id": "ai-transformer-architecture-research",
  "action": "interested",
  "package_name": "com.instagram.android",
  "user_id": "local"
}
```

Positive: `interested`, `save`, `read`, `completed`.
Negative: `dismiss`, `not_interested`, `hide`, `too_advanced`, `too_basic`.

## Knowledge library

```http
POST /api/v1/knowledge/save
```

```json
{ "content_id": "ai-transformer-architecture-research" }
```

```http
GET /api/v1/knowledge/library
DELETE /api/v1/knowledge/save?content_id=ai-transformer-architecture-research
```

## Users and interests

```http
GET /api/v1/users/me
GET /api/v1/interests
PUT /api/v1/users/interests
```

```json
{ "domain": "Semiconductor", "weight": 0.9 }
```

## Metadata

```http
GET /api/v1/meta/domains
```

Returns domain counts and supported Android packages.

## Error format

```json
{ "detail": "Content not found" }
```

Status codes: `200` ok, `404` missing content, `422` validation error, `500`
server error.
