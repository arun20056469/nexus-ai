import time

from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from ..database import get_db
from ..schemas import SearchResponse
from ..services.recommender import search

router = APIRouter(prefix="/api/v1", tags=["search"])


@router.get("/search", response_model=SearchResponse)
def search_content(
    q: str = Query(min_length=1),
    limit: int = Query(default=10, ge=1, le=50),
    db: Session = Depends(get_db),
) -> SearchResponse:
    started = time.perf_counter()
    results = search(db, q, limit=limit)
    elapsed = (time.perf_counter() - started) * 1000.0
    return SearchResponse(query=q, results=results, took_ms=round(elapsed, 2))
