import json
from datetime import datetime
from pathlib import Path

from .config import settings
from .database import SessionLocal
from .models import ContentItem


def _data_path() -> Path:
    path = Path(settings.data_file)
    if path.exists():
        return path
    return Path(__file__).resolve().parents[2] / settings.data_file


def seed_if_empty() -> int:
    """Load the curated seed dataset when the content table is empty."""
    db = SessionLocal()
    try:
        if db.query(ContentItem).count() > 0:
            return 0

        path = _data_path()
        if not path.exists():
            return 0

        rows = json.loads(path.read_text(encoding="utf-8"))
        for row in rows:
            published = row.get("published_at")
            db.add(
                ContentItem(
                    id=row["id"],
                    title=row["title"],
                    description=row.get("description", ""),
                    domain=row["domain"],
                    subdomain=row.get("subdomain", ""),
                    difficulty=row.get("difficulty", "mixed"),
                    source_type=row.get("source_type", "reference"),
                    source_url=row["source_url"],
                    published_at=datetime.fromisoformat(published) if published else None,
                    quality_score=float(row.get("quality_score", 0.7)),
                    language=row.get("language", "en"),
                )
            )
        db.commit()
        return len(rows)
    finally:
        db.close()
