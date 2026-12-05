from fastapi.testclient import TestClient

from app.main import app


def test_health_has_seeded_content() -> None:
    with TestClient(app) as client:
        response = client.get("/health")
        assert response.status_code == 200
        body = response.json()
        assert body["status"] == "ok"
        assert body["content_count"] >= 200


def test_recommendations_are_personalized_by_context() -> None:
    with TestClient(app) as client:
        response = client.get(
            "/api/v1/recommendations",
            params={"package_name": "com.instagram.android", "limit": 5},
        )
        assert response.status_code == 200
        body = response.json()
        assert body["context"] == "social_media"
        assert len(body["recommendations"]) == 5
        domains = {item["domain"] for item in body["recommendations"]}
        assert domains


def test_search_and_feedback_flow() -> None:
    with TestClient(app) as client:
        search = client.get("/api/v1/search", params={"q": "static timing analysis", "limit": 3})
        assert search.status_code == 200
        results = search.json()["results"]
        assert results

        content_id = results[0]["id"]
        feedback = client.post(
            "/api/v1/recommendations/feedback",
            json={"content_id": content_id, "action": "interested"},
        )
        assert feedback.status_code == 200
        assert feedback.json()["status"] == "ok"

        saved = client.post("/api/v1/knowledge/save", json={"content_id": content_id})
        assert saved.status_code == 200
        library = client.get("/api/v1/knowledge/library")
        assert library.status_code == 200
        assert any(item["id"] == content_id for item in library.json())
