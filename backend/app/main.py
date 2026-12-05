from contextlib import asynccontextmanager

from fastapi import FastAPI
from fastapi.middleware.cors import CORSMiddleware

from .config import settings
from .database import Base, SessionLocal, engine
from .models import ContentItem
from .routers import feedback, recommendations, search, users
from .schemas import HealthOut
from .seed import seed_if_empty
from .services.search import index_holder


@asynccontextmanager
async def lifespan(app: FastAPI):
    Base.metadata.create_all(bind=engine)
    seed_if_empty()

    db = SessionLocal()
    try:
        index_holder.reload(db.query(ContentItem).all())
    finally:
        db.close()

    yield


app = FastAPI(
    title=settings.app_name,
    version=settings.app_version,
    description=(
        "Personal technical intelligence API. Hybrid BM25 + semantic retrieval, "
        "personalized ranking and MMR diversity."
    ),
    lifespan=lifespan,
)

origins = [o.strip() for o in settings.allowed_origins.split(",") if o.strip()]
app.add_middleware(
    CORSMiddleware,
    allow_origins=origins or ["*"],
    allow_credentials=False,
    allow_methods=["*"],
    allow_headers=["*"],
)

app.include_router(recommendations.router)
app.include_router(search.router)
app.include_router(feedback.router)
app.include_router(users.router)


@app.get("/health", response_model=HealthOut)
def health() -> HealthOut:
    db = SessionLocal()
    try:
        count = db.query(ContentItem).count()
        database = "postgresql" if "postgres" in settings.database_url else "sqlite"
    finally:
        db.close()
    return HealthOut(
        status="ok",
        version=settings.app_version,
        content_count=int(count),
        database=database,
    )


@app.get("/")
def root() -> dict:
    return {
        "name": settings.app_name,
        "version": settings.app_version,
        "docs": "/docs",
        "health": "/health",
    }
