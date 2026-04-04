# FacultyMS Android App (XML + Kotlin)

Native Android frontend for the existing FacultyMS backend.

## Stack
- Kotlin + XML (ViewBinding)
- MVVM + Repository pattern
- Retrofit + OkHttp
- EncryptedSharedPreferences for JWT session storage
- Bottom navigation + role-aware admin flow

## Features Implemented
- Login (faculty/admin mode)
- Signup (validated with backend-compatible rules)
- Session restore on app launch
- Dashboard (leave counts + approval/rejection notifications)
- My Leaves listing
- Apply Leave (leave type, remaining count, submit)
- Profile + logout
- Admin approvals screen (approve/reject pending requests)

## Backend Compatibility
A small backend change was added in `src/routes/authRouter.js`:
- `POST /login` now returns `token`
- `POST /signup` now returns `token`

This enables mobile auth using `Authorization: Bearer <token>`.

## Project Path
`android-app/`

## Configure Base URL
Edit `android-app/app/build.gradle.kts`:
- `debug` uses `http://10.0.2.2:2713/` (Android emulator to local backend)
- `release` should point to your production backend domain

## Run
1. Open `android-app` in Android Studio (JDK 17).
2. Let Gradle sync.
3. Start backend server.
4. Run app on emulator/device.

## Production Checklist
1. Set real release `BASE_URL` and enforce HTTPS.
2. Add release signing config in Gradle.
3. Keep R8/proguard enabled for release (`isMinifyEnabled = true`).
4. Add Crashlytics/Sentry and analytics events.
5. Add instrumentation/unit tests for critical auth and leave flows.
6. Configure CI pipeline for lint + assembleRelease.

## Notes
- Network security config allows cleartext only for debug local targets (`10.0.2.2`, `localhost`).
- Session is encrypted at rest via AndroidX Security Crypto.
