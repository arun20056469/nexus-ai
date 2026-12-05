from datetime import datetime
from typing import Optional

from pydantic import BaseModel, Field


class ContentOut(BaseModel):
    id: str
    title: str
    description: str
    domain: str
    subdomain: str
    difficulty: str
    source_type: str
    url: str
    published_at: Optional[datetime] = None
    relevance_score: float = 0.0
    reason: str = ""


class RecommendationRequest(BaseModel):
    package_name: str = ""
    context_type: str = "app_open"
    context_source: str = "app_metadata"
    query: Optional[str] = None
    domain_preferences: list[str] = Field(default_factory=list)
    difficulty: str = "mixed"
    limit: int = Field(default=10, ge=1, le=50)
    user_id: Optional[str] = None


class RecommendationResponse(BaseModel):
    context: str
    package_name: str
    recommendations: list[ContentOut]
    generated_by: str
    model_version: str
    cached: bool = False


class FeedbackIn(BaseModel):
    content_id: str
    action: str
    package_name: str = ""
    user_id: Optional[str] = None


class InterestIn(BaseModel):
    domain: str
    weight: float = Field(ge=0.0, le=1.0)


class InterestsResponse(BaseModel):
    user_id: str
    interests: dict[str, float]


class SearchResponse(BaseModel):
    query: str
    results: list[ContentOut]
    took_ms: float


class SaveIn(BaseModel):
    content_id: str
    user_id: Optional[str] = None


class HealthOut(BaseModel):
    status: str
    version: str
    content_count: int
    database: str
