# Deployment

## Free option A — Render (recommended)

The repository contains `render.yaml`.

1. Push the repo to GitHub.
2. Sign in to [Render](https://render.com) and choose **New → Blueprint**.
3. Connect the repository. Render reads `render.yaml` and creates a free Docker
   web service named `nexus-ai-api`.
4. Wait for the image build and open:
   ```
   https://nexus-ai-api.onrender.com/health
   ```
5. In the Android app dashboard, set **Base URL** to that URL (with trailing `/`).

Notes:

- Free instances sleep after inactivity; the first request may take ~30 s.
- The default SQLite database is ephemeral on Render. To persist feedback and
  saved items, create a free Postgres database (Neon or Supabase) and add:
  ```
  DATABASE_URL=postgresql+psycopg://USER:PASSWORD@HOST/DBNAME
  ```
  as an environment variable in Render.
- The backend seeds 200 resources automatically on first startup.

## Free option B — Fly.io

```bash
cd backend
fly launch --no-deploy        # accept the detected Dockerfile
fly deploy
fly open /health
```

Add a volume if you want SQLite persistence:

```bash
fly volumes create nexus_data --size 1
```

## Free option C — Railway / Koyeb / any Docker host

Build the image:

```bash
docker build -t nexus-ai-api ./backend
docker run -p 8000:8000 nexus-ai-api
```

Push the image to the platform's registry and expose port `8000`. Health check
path: `/health`.

## Local Docker Compose

```bash
docker compose up --build
```

API at `http://localhost:8000`.

## Deploy the Android app

The APK is built by GitHub Actions.

1. Push to `main` → workflow **Build Android APK** runs.
2. Download the `nexus-ai-debug-apk` artifact from the run page.
3. Install on the phone (`adb install -r app-debug.apk`).

To publish a downloadable release automatically:

```bash
git tag v0.1.0
git push origin v0.1.0
```

The `release` job attaches `app-debug.apk` to the GitHub Release.

### Signed release build (optional)

Generate a keystore (never commit it):

```bash
keytool -genkeypair -v -keystore nexus-release.jks \
  -alias nexus -keyalg RSA -keysize 2048 -validity 10000
```

Add these GitHub repository secrets:

- `NEXUS_KEYSTORE_BASE64` (base64 of the `.jks`)
- `NEXUS_KEYSTORE_PASSWORD`
- `NEXUS_KEY_ALIAS`
- `NEXUS_KEY_PASSWORD`

Then extend `.github/workflows/android.yml` with a decoding step and
`./gradlew assembleRelease`. Until then, the debug APK is fully usable for
personal sideloading.

## Environment variables

| Variable | Default | Purpose |
|----------|---------|---------|
| `DATABASE_URL` | `sqlite:///./nexus.db` | SQLAlchemy connection string |
| `DEFAULT_USER` | `local` | Single-user personalization bucket |
| `ALLOWED_ORIGINS` | `*` | CORS origins (comma-separated) |
| `HYBRID_ALPHA` | `0.45` | BM25 vs semantic weight |
| `MMR_LAMBDA` | `0.70` | Relevance vs diversity |

## Post-deploy checklist

- [ ] `/health` returns `status: ok` and `content_count >= 200`
- [ ] `/api/v1/recommendations?package_name=com.instagram.android` returns items
- [ ] `/docs` loads
- [ ] Android app Base URL points to the deployment
- [ ] Dashboard shows usage access + overlay granted
- [ ] Floating bubble appears in a supported app
- [ ] Offline fallback verified by disabling Wi-Fi
