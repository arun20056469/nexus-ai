"""Recommendation orchestration: context -> hybrid retrieval -> rank -> MMR."""

from __future__ import annotations

from datetime import datetime

from sqlalchemy.orm import Session

from ..config import settings
from ..models import ContentItem, RecommendationEvent, UserInterest
from ..schemas import ContentOut, RecommendationRequest, RecommendationResponse
from .ranking import mmr_select, rank
from .search import index_holder

PACKAGE_CONTEXT: dict[str, tuple[str, list[str]]] = {
    "com.instagram.android": ("social_media", ["AI", "Semiconductor", "Software Engineering"]),
    "com.google.android.youtube": ("video", ["AI", "Semiconductor", "Software Engineering"]),
    "com.android.chrome": ("browser", ["Software Engineering", "Cybersecurity", "Cloud & DevOps"]),
    "com.whatsapp": ("messaging", ["AI", "Cybersecurity", "Embedded Systems"]),
    "com.linkedin.android": ("professional", ["Software Engineering", "Semiconductor", "Cloud & DevOps"]),
    "com.reddit.frontpage": ("community", ["AI", "Semiconductor", "Cybersecurity"]),
    "com.github.android": ("developer", ["Software Engineering", "AI", "Cloud & DevOps"]),
    "com.google.android.gm": ("email", ["Software Engineering", "Cybersecurity", "Data Engineering"]),
    "com.google.android.apps.photos": ("media", ["AI", "Embedded Systems"]),
    "com.spotify.music": ("audio", ["AI", "Software Engineering"]),
}

DEFAULT_DOMAINS = ["AI", "Software Engineering", "Semiconductor"]
NEGATIVE_ACTIONS = {"dismiss", "not_interested", "hide", "too_advanced", "too_basic"}
SEEN_ACTIONS = {"read", "completed", "dismiss", "not_interested", "hide"}


def user_interest_map(db: Session, user_id: str) -> dict[str, float]:
    rows = db.query(UserInterest).filter(UserInterest.user_id == user_id).all()
    return {row.domain: float(row.interest_weight) for row in rows}


def seen_content_ids(db: Session, user_id: str) -> set[str]:
    rows = (
        db.query(RecommendationEvent.content_id)
        .filter(
            RecommendationEvent.user_id == user_id,
            RecommendationEvent.action.in_(SEEN_ACTIONS),
        )
        .all()
    )
    return {row[0] for row in rows}


def resolve_context(package_name: str) -> tuple[str, list[str]]:
    return PACKAGE_CONTEXT.get(package_name, ("general", list(DEFAULT_DOMAINS)))


def to_content_out(item: ContentItem, score: float) -> ContentOut:
    reason = f"{item.domain}"
    if item.subdomain:
        reason += f" · {item.subdomain}"
    return ContentOut(
        id=item.id,
        title=item.title,
        description=item.description,
        domain=item.domain,
        subdomain=item.subdomain,
        difficulty=item.difficulty,
        source_type=item.source_type,
        url=item.source_url,
        published_at=item.published_at,
        relevance_score=round(float(score), 4),
        reason=reason,
    )


def recommend(db: Session, request: RecommendationRequest) -> RecommendationResponse:
    user_id = request.user_id or settings.default_user
    context, default_domains = resolve_context(request.package_name)

    interests = user_interest_map(db, user_id)
    domains = list(dict.fromkeys(request.domain_preferences or default_domains))

    # Interests influence ranking, domains influence retrieval.
    query_parts = [context, *domains]
    if request.query:
        query_parts.append(request.query)
    query = " ".join(query_parts)

    index = index_holder.get()
    candidates = index.hybrid(query, alpha=settings.hybrid_alpha, top_k=80)

    ranked = rank(
        candidates,
        interests=interests or {domain: 0.6 for domain in domains},
        requested_difficulty=request.difficulty,
        seen_ids=seen_content_ids(db, user_id),
        now=datetime.utcnow(),
    )
    selected = mmr_select(ranked, limit=request.limit, lambda_=settings.mmr_lambda)

    return RecommendationResponse(
        context=context,
        package_name=request.package_name,
        recommendations=[to_content_out(item, score) for item, score in selected],
        generated_by="hybrid_recommendation_engine",
        model_version="bm25+hashed-embedding+mmr-v1",
        cached=False,
    )


def search(db: Session, query: str, limit: int = 10) -> list[ContentOut]:
    index = index_holder.get()
    candidates = index.hybrid(query, alpha=settings.hybrid_alpha, top_k=max(limit * 4, 20))
    ranked = rank(candidates, interests={}, requested_difficulty="mixed", seen_ids=set())
    return [to_content_out(item, score) for item, score in ranked[:limit]]
