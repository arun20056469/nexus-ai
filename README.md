# NEXUS AI — Universal Android Technical Intelligence

NEXUS AI turns your Android phone into a personal technical discovery layer for
AI, software engineering, semiconductors, cybersecurity, data engineering and
embedded systems.

**Repository:** https://github.com/arun20056469/nexus-ai
**Download APK (latest v0.3.0):** https://github.com/arun20056469/nexus-ai/releases/tag/v0.3.0
**One-click backend deploy (free):** [![Deploy to Render](https://render.com/images/deploy-to-render-button.svg)](https://render.com/deploy?repo=https://github.com/arun20056469/nexus-ai)

It runs **alongside** your apps (Instagram, YouTube, Chrome, WhatsApp, LinkedIn,
Reddit, GitHub and more) as an independent assistant:

- **Automatic contextual recommendations** when you open a supported app.
- **Floating assistant bubble** you can tap from any screen.
- **Technical feed** inside the app.
- **Offline mode** with a bundled recommendation set.
- **Personalized ranking** driven by explicit feedback.

It never injects content into another app's native feed. App detection is
metadata-only (`UsageStatsManager`), and no screen scraping is used.

---

## What works in v0.2 (verified)

| Component | Status |
|-----------|--------|
| Android app (Kotlin + Jetpack Compose) | Builds to a debug APK |
| In-app technical feed on launch | Shows picks immediately (no setup required) |
| Foreground app detection | `UsageStatsManager` (metadata only) |
| Floating overlay bubble + panel | `TYPE_APPLICATION_OVERLAY` |
| Per-app enable/disable profiles | Instagram, YouTube, Chrome, WhatsApp, LinkedIn, Reddit, GitHub |
| Domain + difficulty filters | 7 domains, Beginner/Intermediate/Advanced/All |
| Offline curated recommendations | 35+ bundled free resources (beginner to advanced) |
| FastAPI backend | Running and tested |
| Seed dataset | 200 curated technical resources |
| Hybrid retrieval | BM25 + hashed semantic embeddings |
| Personalized ranking | Relevance + interest + freshness + quality + difficulty + novelty |
| Diversity | MMR |
| Feedback loop | Updates interest weights |
| Knowledge library | Save/list content |
| CI templates | Ready in `ci/` (enable with GitHub `workflow` scope) |

---

## Repository layout

```
.
├── android/                 Kotlin + Jetpack Compose app
│   ├── app/                 Single-module MVP (screens, services, data)
│   └── gradle/wrapper/
├── backend/                 FastAPI recommendation API
│   ├── app/
│   │   ├── routers/         HTTP endpoints
│   │   ├── services/        search, ranking, recommender
│   │   ├── seed.py          dataset loader
│   │   └── main.py
│   ├── data/                content_seed.json (200 items)
│   ├── scripts/             seed generator + smoke test
│   └── tests/
├── docs/                    architecture, permissions, API, deploy
├── .github/workflows/       Android build/release + backend CI
├── docker-compose.yml
├── render.yaml              one-click free Render deploy
├── LICENSE                  MIT
└── README.md
```

---

## 1. Run the backend locally

```bash
cd backend
python -m venv .venv
# Windows
.venv\Scripts\activate
# macOS/Linux
# source .venv/bin/activate

pip install -r requirements.txt
python scripts/generate_seed.py     # writes data/content_seed.json
uvicorn app.main:app --reload --host 0.0.0.0 --port 8000
```

Open:

- API docs: http://localhost:8000/docs
- Health: http://localhost:8000/health
- Recommendations: http://localhost:8000/api/v1/recommendations?package_name=com.instagram.android&limit=5

SQLite is used by default (`nexus.db`). Set `DATABASE_URL` to a PostgreSQL +
pgvector instance later for production.

### Docker

```bash
docker compose up --build
```

---

## 2. Build the Android APK

Requirements: JDK 21, Android SDK (platform 35, build-tools 35).

```bash
cd android
# Linux/macOS
./gradlew assembleDebug
# Windows
gradlew.bat assembleDebug
```

APK output:

```
android/app/build/outputs/apk/debug/app-debug.apk
```

Or enable the GitHub Actions workflow (requires the `workflow` token scope):

1. Run `gh auth refresh -s workflow`.
2. Copy the templates: `mkdir -p .github/workflows && cp ci/android.yml ci/backend.yml .github/workflows/`.
3. Commit and push.
4. Open **Actions → Build Android APK** and download the artifact.
5. To publish a release, push a tag: `git tag v0.1.0 && git push origin v0.1.0`.

See [`ci/README.md`](ci/README.md) for details.

---

## 3. Install on your Samsung Galaxy A55

1. Download `app-debug.apk` to the phone (or use `adb install -r app-debug.apk`).
2. Open the APK and allow installation from your browser/Files app.
3. If Samsung blocks the install, open **Settings → Security and privacy → Auto Blocker** and turn it off temporarily (re-enable after installing).
4. Launch **NEXUS AI** and complete onboarding.

### Required Samsung A55 settings

| Setting | Path |
|---------|------|
| Usage access | Settings → Apps → Special access → Usage data access → NEXUS AI → Allow |
| Display over other apps | Settings → Apps → Special access → Display over other apps → NEXUS AI → Allow |
| Notifications | Allow when prompted (Android 13+) |
| Battery | Settings → Battery and device care → Battery → Background usage limits → add NEXUS AI to **Never sleeping apps** |

Tap **Start assistant** in the app. Open Instagram or YouTube: the floating
`N` bubble appears and a technical panel opens with contextual picks.

### Point the app at your backend

In the dashboard, set **Recommendation API → Base URL**:

- Emulator on same PC: `http://10.0.2.2:8000/`
- Physical phone on same Wi-Fi: `http://<your-pc-lan-ip>:8000/`
- Deployed server: `https://your-service.onrender.com/`

If the API is unreachable, the app automatically falls back to bundled offline
recommendations.

---

## 4. Deploy the backend on a free platform

The repo includes `render.yaml` for a free Render Docker web service.

1. Push this repository to GitHub.
2. In Render: **New → Blueprint**, connect the repo, apply `render.yaml`.
3. Wait for the build; open `https://<service>.onrender.com/health`.
4. Paste that URL into the Android app's **Base URL** field.

Details and alternatives (Fly.io, Railway, Docker VPS) are in
[`docs/DEPLOY.md`](docs/DEPLOY.md).

> Render's free tier sleeps after inactivity, so the first request can take
> ~30 seconds. The app's offline fallback keeps working meanwhile.

For persistent data, create a free PostgreSQL database (Neon, Supabase) and set
`DATABASE_URL` in the Render dashboard.

---

## 5. API overview

| Method | Endpoint | Purpose |
|--------|----------|---------|
| GET | `/health` | Service + content count |
| GET | `/api/v1/recommendations` | Contextual recommendations |
| POST | `/api/v1/context/app-open` | Recommendation by app context |
| GET | `/api/v1/search?q=` | Hybrid technical search |
| POST | `/api/v1/recommendations/feedback` | Like / dismiss / save |
| POST | `/api/v1/knowledge/save` | Save to library |
| GET | `/api/v1/knowledge/library` | Saved content |
| GET | `/api/v1/users/me` | Profile + interests |
| PUT | `/api/v1/users/interests` | Set domain weight |
| GET | `/api/v1/meta/domains` | Domains + supported packages |

Full examples: [`docs/API.md`](docs/API.md).

---

## Architecture

```
Android app (Kotlin)
  ├─ Compose dashboard + technical feed
  ├─ UsageStatsManager foreground detection
  ├─ Foreground service + overlay bubble/panel
  ├─ Retrofit client with offline fallback
  └─ SharedPreferences profiles
            │  HTTPS
            ▼
FastAPI backend
  ├─ BM25 (rank-bm25) + hashed semantic embeddings
  ├─ Hybrid retrieval (alpha = 0.45)
  ├─ Weighted personalized ranking
  ├─ MMR diversity
  ├─ Feedback → interest weights
  └─ SQLite (default) / PostgreSQL + pgvector
```

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for details.

---

## Privacy and safety

- No password, OTP, payment or banking data collection.
- No screen scraping; no accessibility service in this MVP.
- App foreground detection uses metadata only.
- Network calls are HTTPS by default; cleartext is allowed only so you can test a
  local development server.
- The assistant is read-only: it retrieves and recommends, it does not act in
  other apps.

---

## Roadmap

- [x] Week 1–4: Android foundation, app detection, overlay, backend slice
- [x] Seed dataset + hybrid retrieval + ranking + MMR
- [x] Feedback, knowledge library, CI/CD
- [ ] Room cache + encrypted preferences
- [ ] Real embeddings (BGE/E5) + pgvector
- [ ] Ingestion jobs (arXiv, GitHub, Hugging Face, RSS)
- [ ] LLM explanations and summarization (LangGraph)
- [ ] On-device lightweight classifier

---

## License

MIT. See [`LICENSE`](LICENSE).
