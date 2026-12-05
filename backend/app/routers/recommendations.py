from fastapi import APIRouter, Depends, Query
from sqlalchemy.orm import Session

from ..database import get_db
from ..schemas import RecommendationRequest, RecommendationResponse
from ..services.recommender import recommend

router = APIRouter(prefix="/api/v1", tags=["recommendations"])


@router.post("/context/app-open", response_model=RecommendationResponse)
def app_open(payload: RecommendationRequest, db: Session = Depends(get_db)) -> RecommendationResponse:
    return recommend(db, payload)


@router.get("/recommendations", response_model=RecommendationResponse)
def get_recommendations(
    package_name: str = Query(default=""),
    domains: str = Query(default="", description="Comma separated domains"),
    difficulty: str = Query(default="mixed"),
    limit: int = Query(default=10, ge=1, le=50),
    query: str = Query(default=""),
    user_id: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> RecommendationResponse:
    request = RecommendationRequest(
        package_name=package_name,
        domain_preferences=[d.strip() for d in domains.split(",") if d.strip()],
        difficulty=difficulty,
        limit=limit,
        query=query or None,
        user_id=user_id,
    )
    return recommend(db, request)
