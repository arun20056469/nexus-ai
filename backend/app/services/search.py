"""Lexical (BM25) + semantic (hashed embedding) hybrid retrieval."""

from __future__ import annotations

import hashlib
import re
from typing import Optional

import numpy as np
from rank_bm25 import BM25Okapi

from ..config import settings
from ..models import ContentItem

TOKEN_RE = re.compile(r"[a-zA-Z0-9_+#.\-]+")
EMBED_DIM = 512


def tokenize(text: str) -> list[str]:
    return [token.lower() for token in TOKEN_RE.findall(text or "")]


def _normalize(values: np.ndarray) -> np.ndarray:
    if values.size == 0:
        return values
    lo = float(values.min())
    hi = float(values.max())
    if hi - lo < 1e-9:
        return np.zeros_like(values)
    return (values - lo) / (hi - lo)


def embed(text: str, dim: int = EMBED_DIM) -> np.ndarray:
    """Deterministic hashed bag-of-words embedding.

    This keeps the MVP dependency-free and offline. Swap with BGE/E5
    sentence embeddings in Phase 6 without changing the ranking contract.
    """
    vector = np.zeros(dim, dtype=np.float32)
    for token in tokenize(text):
        digest = int(hashlib.md5(token.encode("utf-8")).hexdigest(), 16)
        index = digest % dim
        sign = 1.0 if (digest >> 8) % 2 == 0 else -1.0
        vector[index] += sign
    norm = float(np.linalg.norm(vector))
    return vector / norm if norm else vector


def content_text(item: ContentItem) -> str:
    return " ".join(
        [
            item.title or "",
            item.description or "",
            item.domain or "",
            item.subdomain or "",
            item.source_type or "",
        ]
    )


class SearchIndex:
    def __init__(self, items: list[ContentItem]):
        self.items = items
        self.documents = [tokenize(content_text(item)) for item in items]
        self.bm25: Optional[BM25Okapi] = (
            BM25Okapi(self.documents) if self.documents else None
        )
        self.vectors = np.array(
            [embed(content_text(item)) for item in items], dtype=np.float32
        ) if items else np.zeros((0, EMBED_DIM), dtype=np.float32)

    def bm25_scores(self, query: str) -> np.ndarray:
        tokens = tokenize(query)
        if self.bm25 is None or not tokens:
            return np.zeros(len(self.items), dtype=np.float32)
        return np.asarray(self.bm25.get_scores(tokens), dtype=np.float32)

    def vector_scores(self, query: str) -> np.ndarray:
        if not len(self.items):
            return np.zeros(0, dtype=np.float32)
        query_vec = embed(query)
        return self.vectors @ query_vec

    def hybrid(self, query: str, alpha: float | None = None, top_k: int = 60) -> list[tuple[ContentItem, float]]:
        if not self.items:
            return []
        alpha = settings.hybrid_alpha if alpha is None else alpha
        lexical = _normalize(self.bm25_scores(query))
        semantic = _normalize(self.vector_scores(query))
        combined = alpha * lexical + (1.0 - alpha) * semantic
        order = np.argsort(-combined)[: max(top_k, 1)]
        return [(self.items[int(i)], float(combined[int(i)])) for i in order]


class IndexHolder:
    def __init__(self) -> None:
        self.items: list[ContentItem] = []
        self.index: Optional[SearchIndex] = None

    def reload(self, items: list[ContentItem]) -> None:
        self.items = items
        self.index = SearchIndex(items)

    def get(self) -> SearchIndex:
        if self.index is None:
            self.index = SearchIndex(self.items)
        return self.index


index_holder = IndexHolder()
