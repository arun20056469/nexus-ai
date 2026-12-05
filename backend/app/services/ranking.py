"""Personalized scoring and MMR diversity selection."""

from __future__ import annotations

import math
from datetime import datetime
from typing import Iterable

import numpy as np

from ..models import ContentItem
from .search import embed

DIFFICULTY_LEVELS = {"beginner": 0, "intermediate": 1, "advanced": 2, "mixed": 1}


def freshness_score(published_at: datetime | None, now: datetime | None = None) -> float:
    if published_at is None:
        return 0.5
    now = now or datetime.utcnow()
    age_days = max((now - published_at).days, 0)
    # ~2 year half-life
    return float(math.exp(-age_days / 730.0))


def difficulty_score(item_level: str, requested: str) -> float:
    if requested == "mixed":
        return 0.8
    target = DIFFICULTY_LEVELS.get(requested, 1)
    actual = DIFFICULTY_LEVELS.get(item_level, 1)
    distance = abs(target - actual)
    return 1.0 if distance == 0 else (0.6 if distance == 1 else 0.25)


def interest_score(domain: str, interests: dict[str, float]) -> float:
    return float(interests.get(domain, 0.4))


def rank(
    candidates: Iterable[tuple[ContentItem, float]],
    interests: dict[str, float],
    requested_difficulty: str = "mixed",
    seen_ids: set[str] | None = None,
    now: datetime | None = None,
) -> list[tuple[ContentItem, float]]:
    seen_ids = seen_ids or set()
    now = now or datetime.utcnow()
    scored: list[tuple[ContentItem, float]] = []

    for item, relevance in candidates:
        relevance = max(0.0, min(1.0, relevance))
        interest = interest_score(item.domain, interests)
        fresh = freshness_score(item.published_at, now)
        quality = max(0.0, min(1.0, item.quality_score or 0.5))
        difficulty = difficulty_score(item.difficulty, requested_difficulty)
        novelty = 0.15 if item.id in seen_ids else 1.0

        score = (
            0.30 * relevance
            + 0.20 * interest
            + 0.15 * fresh
            + 0.15 * quality
            + 0.10 * difficulty
            + 0.10 * novelty
        )
        scored.append((item, score))

    scored.sort(key=lambda pair: pair[1], reverse=True)
    return scored


def mmr_select(
    ranked: list[tuple[ContentItem, float]],
    limit: int,
    lambda_: float = 0.70,
) -> list[tuple[ContentItem, float]]:
    """Maximal Marginal Relevance: relevant but not repetitive."""
    if limit <= 0 or not ranked:
        return []

    pool = list(ranked)
    selected: list[tuple[ContentItem, float]] = []
    selected_vecs: list[np.ndarray] = []

    while pool and len(selected) < limit:
        best_index = 0
        best_value = -1e9
        for i, (item, score) in enumerate(pool):
            if not selected_vecs:
                value = score
            else:
                vec = embed(f"{item.title} {item.description}")
                redundancy = max(float(np.dot(vec, sv)) for sv in selected_vecs)
                value = lambda_ * score - (1.0 - lambda_) * redundancy
            if value > best_value:
                best_value = value
                best_index = i

        item, score = pool.pop(best_index)
        selected.append((item, score))
        selected_vecs.append(embed(f"{item.title} {item.description}"))

    return selected
