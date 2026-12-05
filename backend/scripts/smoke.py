"""Local smoke test: boots the app, checks health, recommendations, search, feedback."""

import json

from fastapi.testclient import TestClient

from app.main import app


def main() -> None:
    with TestClient(app) as client:
        health = client.get("/health").json()
        print("HEALTH:", json.dumps(health))

        recs = client.get(
            "/api/v1/recommendations",
            params={
                "package_name": "com.instagram.android",
                "limit": 5,
                "difficulty": "mixed",
            },
        )
        assert recs.status_code == 200, recs.text
        body = recs.json()
        print("CONTEXT:", body["context"], "| COUNT:", len(body["recommendations"]))
        for item in body["recommendations"]:
            print(f"  - [{item['domain']}] {item['title']} ({item['relevance_score']})")
        assert len(body["recommendations"]) == 5

        search = client.get("/api/v1/search", params={"q": "RTL Verilog timing", "limit": 3})
        assert search.status_code == 200, search.text
        print("SEARCH:", [x["title"] for x in search.json()["results"]])

        first_id = body["recommendations"][0]["id"]
        feedback = client.post(
            "/api/v1/recommendations/feedback",
            json={"content_id": first_id, "action": "interested"},
        )
        assert feedback.status_code == 200, feedback.text
        print("FEEDBACK:", feedback.json())

        saved = client.post("/api/v1/knowledge/save", json={"content_id": first_id})
        assert saved.status_code == 200, saved.text
        library = client.get("/api/v1/knowledge/library").json()
        print("LIBRARY COUNT:", len(library))

        print("SMOKE TEST PASSED")


if __name__ == "__main__":
    main()
