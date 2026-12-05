# CI workflow templates

These are ready-to-use GitHub Actions workflows, temporarily parked here because
the GitHub token used to create this repository does not have the `workflow`
scope (required to push files under `.github/workflows/`).

## Enable automation

```bash
# 1. Grant the workflow scope (opens a browser to confirm)
gh auth refresh -s workflow

# 2. Move the templates into place
mkdir -p .github/workflows
cp ci/android.yml ci/backend.yml .github/workflows/

# 3. Push
git add .github/workflows
git commit -m "ci: enable Android build and backend tests"
git push
```

Alternatively, create the files directly from the GitHub web UI:
**Add file → Create new file → `.github/workflows/android.yml`** and paste the
contents of `ci/android.yml` (repeat for `backend.yml`).

## What they do

- `android.yml` — builds `app-debug.apk` on every push to `main`, uploads it as
  an artifact, and attaches it to a GitHub Release when a `v*` tag is pushed.
- `backend.yml` — installs Python 3.12 dependencies, regenerates the seed
  dataset, and runs the pytest suite.
