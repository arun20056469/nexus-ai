from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy.orm import Session

from ..config import settings
from ..database import get_db
from ..models import ContentItem, RecommendationEvent, SavedContent, UserInterest
from ..schemas import ContentOut, FeedbackIn, SaveIn
from ..services.recommender import to_content_out

router = APIRouter(prefix="/api/v1", tags=["feedback"])

POSITIVE_ACTIONS = {"interested", "save", "read", "completed"}
NEGATIVE_ACTIONS = {"dismiss", "not_interested", "hide", "too_advanced", "too_basic"}


def _adjust_interest(db: Session, user_id: str, domain: str, delta: float) -> None:
    row = (
        db.query(UserInterest)
        .filter(UserInterest.user_id == user_id, UserInterest.domain == domain)
        .first()
    )
    if row is None:
        row = UserInterest(
            user_id=user_id,
            domain=domain,
            interest_weight=max(0.0, min(1.0, 0.5 + delta)),
        )
        db.add(row)
    else:
        row.interest_weight = max(0.0, min(1.0, row.interest_weight + delta))


@router.post("/recommendations/feedback")
def submit_feedback(payload: FeedbackIn, db: Session = Depends(get_db)) -> dict:
    user_id = payload.user_id or settings.default_user
    item = db.get(ContentItem, payload.content_id)
    if item is None:
        raise HTTPException(status_code=404, detail="Content not found")

    db.add(
        RecommendationEvent(
            user_id=user_id,
            package_name=payload.package_name,
            content_id=payload.content_id,
            action=payload.action,
        )
    )

    if payload.action in POSITIVE_ACTIONS:
        _adjust_interest(db, user_id, item.domain, 0.05)
    elif payload.action in NEGATIVE_ACTIONS:
        _adjust_interest(db, user_id, item.domain, -0.05)

    db.commit()
    return {"status": "ok", "action": payload.action, "content_id": payload.content_id}


@router.post("/knowledge/save")
def save_content(payload: SaveIn, db: Session = Depends(get_db)) -> dict:
    user_id = payload.user_id or settings.default_user
    if db.get(ContentItem, payload.content_id) is None:
        raise HTTPException(status_code=404, detail="Content not found")
    exists = (
        db.query(SavedContent)
        .filter(
            SavedContent.user_id == user_id,
            SavedContent.content_id == payload.content_id,
        )
        .first()
    )
    if not exists:
        db.add(SavedContent(user_id=user_id, content_id=payload.content_id))
        db.commit()
    return {"status": "ok", "saved": True, "content_id": payload.content_id}


@router.delete("/knowledge/save")
def unsave_content(
    content_id: str = Query(...),
    user_id: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> dict:
    user_id = user_id or settings.default_user
    row = (
        db.query(SavedContent)
        .filter(
            SavedContent.user_id == user_id,
            SavedContent.content_id == content_id,
        )
        .first()
    )
    if row:
        db.delete(row)
        db.commit()
    return {"status": "ok", "saved": False, "content_id": content_id}


@router.get("/knowledge/library", response_model=list[ContentOut])
def library(
    user_id: str | None = Query(default=None),
    limit: int = Query(default=100, ge=1, le=200),
    db: Session = Depends(get_db),
) -> list[ContentOut]:
    user_id = user_id or settings.default_user
    rows = (
        db.query(ContentItem)
        .join(SavedContent, SavedContent.content_id == ContentItem.id)
        .filter(SavedContent.user_id == user_id)
        .order_by(SavedContent.created_at.desc())
        .limit(limit)
        .all()
    )
    return [to_content_out(item, 1.0) for item in rows]
