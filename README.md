# Leave Management System (FacultyMS)

Production-oriented full-stack project with:
- Node.js + Express + MongoDB backend
- Native Android app (Kotlin + XML) in `android-app/`

## Project Structure
- `src/` - Backend source (routes, models, config, middleware)
- `android-app/` - Android Studio project
- `.env.example` - Environment variable template (safe to commit)
- `.env` - Local secrets (ignored)

## Local Setup

### 1) Backend
```bash
npm install
cp .env.example .env
npm run dev
```

### 2) Android app
1. Open `android-app/` in Android Studio
2. Sync Gradle
3. Run on emulator/device

## Security Notes
- Never commit `.env`, API keys, passwords, keystores
- Use strong `JWT_SECRET` in production
- Use HTTPS backend URL for release app builds

## GitHub Push (first time)
```bash
cd /Users/khushikumari/Downloads/FacultyMS-BE-main
git init
git branch -M main
git add .
git commit -m "Initial commit: backend + Android app"
git remote add origin <YOUR_GITHUB_REPO_URL>
git push -u origin main
```
