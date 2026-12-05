from fastapi import APIRouter, Depends, Query
from sqlalchemy import func
from sqlalchemy.orm import Session

from ..config import settings
from ..database import get_db
from ..models import ContentItem, SavedContent, UserInterest
from ..schemas import InterestIn, InterestsResponse
from ..services.recommender import PACKAGE_CONTEXT

router = APIRouter(prefix="/api/v1", tags=["users"])


@router.get("/users/me")
def me(
    user_id: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> dict:
    user_id = user_id or settings.default_user
    interests = db.query(UserInterest).filter(UserInterest.user_id == user_id).all()
    saved_count = (
        db.query(func.count(SavedContent.id))
        .filter(SavedContent.user_id == user_id)
        .scalar()
        or 0
    )
    return {
        "user_id": user_id,
        "interests": {row.domain: row.interest_weight for row in interests},
        "saved_count": int(saved_count),
        "enabled_profiles": list(PACKAGE_CONTEXT.keys()),
    }


@router.get("/interests", response_model=InterestsResponse)
def get_interests(
    user_id: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> InterestsResponse:
    user_id = user_id or settings.default_user
    rows = db.query(UserInterest).filter(UserInterest.user_id == user_id).all()
    return InterestsResponse(
        user_id=user_id,
        interests={row.domain: row.interest_weight for row in rows},
    )


@router.put("/users/interests")
def set_interest(
    payload: InterestIn,
    user_id: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> dict:
    user_id = user_id or settings.default_user
    row = (
        db.query(UserInterest)
        .filter(UserInterest.user_id == user_id, UserInterest.domain == payload.domain)
        .first()
    )
    if row is None:
        row = UserInterest(
            user_id=user_id,
            domain=payload.domain,
            interest_weight=payload.weight,
        )
        db.add(row)
    else:
        row.interest_weight = payload.weight
    db.commit()
    return {"status": "ok", "domain": payload.domain, "weight": payload.weight}


@router.get("/meta/domains")
def domains(db: Session = Depends(get_db)) -> dict:
    rows = db.query(ContentItem.domain, func.count(ContentItem.id)).group_by(ContentItem.domain).all()
    return {
        "domains": [{"name": name, "count": int(count)} for name, count in rows],
        "supported_packages": list(PACKAGE_CONTEXT.keys()),
    }
