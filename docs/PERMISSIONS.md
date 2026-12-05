# Android Permissions & Samsung A55 Setup

NEXUS AI requests capabilities progressively. Nothing beyond internet access is
required at install time.

## Permission matrix

| Capability | Android permission / access | Why | Required? |
|------------|----------------------------|-----|-----------|
| Foreground app detection | `PACKAGE_USAGE_STATS` (special app access) | Know which app is open (package name only) | Yes |
| Floating assistant | `SYSTEM_ALERT_WINDOW` | Draw the bubble/panel over other apps | Yes |
| Backend / research APIs | `INTERNET`, `ACCESS_NETWORK_STATE` | Fetch recommendations | Yes |
| Notifications | `POST_NOTIFICATIONS` (Android 13+) | Optional alerts | Optional |
| Foreground service | `FOREGROUND_SERVICE`, `FOREGROUND_SERVICE_SPECIAL_USE` | Keep the assistant alive while enabled | Yes for overlay |
| Screen content | Accessibility service | Not used in v0.1 | No |
| Microphone | `RECORD_AUDIO` | Voice assistant (future) | No |
| All packages | `QUERY_ALL_PACKAGES` | Not used; targeted detection only | No |

## Samsung Galaxy A55 step-by-step

### 1. Install the APK

- Transfer `app-debug.apk` to the phone, or run:
  ```bash
  adb install -r app-debug.apk
  ```
- If prompted, allow **Install unknown apps** for the Files/browser app.
- If One UI blocks the install, open **Settings → Security and privacy → Auto Blocker** and turn it off temporarily. Re-enable it after installation if you want.

### 2. Usage access

Settings → Apps → **Special access** → **Usage data access** → **NEXUS AI** →
**Allow usage tracking**.

> On some One UI builds the path is Settings → Apps → ⋮ → Special access →
> Usage data access.

Without this, the app cannot detect the foreground app. The dashboard shows
"Granted" once enabled.

### 3. Display over other apps

Settings → Apps → **Special access** → **Display over other apps** → **NEXUS AI**
→ **Allow**.

Without this, the floating bubble cannot appear.

### 4. Notifications (optional)

Allow notifications when prompted. On Android 13+ the app asks at runtime.

### 5. Battery optimization

Settings → **Battery and device care** → **Battery** → **Background usage
limits** → **Never sleeping apps** → **+** → add **NEXUS AI**.

This prevents One UI from killing the assistant service.

### 6. Start the assistant

Open NEXUS AI → **Start assistant**. A persistent low-priority notification and
the floating `N` bubble appear.

Open Instagram, YouTube, Chrome, WhatsApp, LinkedIn, Reddit or GitHub. For each
enabled app, the bubble shows contextual technical picks.

## Behavior notes

- App detection reads only the foreground **package name** and timestamp.
- No messages, passwords, banking screens or screen content are read.
- The panel is non-focusable so the underlying app remains usable.
- Tapping a recommendation opens the source URL in your browser.
- Disable per-app profiles from the dashboard at any time.
- Stop the assistant from the dashboard or by stopping the notification.

## Troubleshooting

| Symptom | Fix |
|---------|-----|
| Bubble never appears | Verify overlay permission; restart the assistant |
| "Usage access" always shows Grant | Re-open Settings and toggle usage access off/on |
| Assistant stops after a while | Add to Never sleeping apps; disable battery optimization |
| Recommendations look offline | Backend unreachable; check the Base URL and network |
| First request is slow | Render free tier cold start (~30 s) |
