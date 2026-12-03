# silentvoix-native

Native-app workspace for SilentVoix: a native Android app and a Java backend.

| Project | Purpose | Stack | Build |
|---|---|---|---|
| [`android/`](android/README.md) | Native Android client (`com.silentvoix.app`) | Kotlin, Jetpack Compose + Material 3 | Gradle (Kotlin DSL) |
| [`backend-java/`](backend-java/README.md) | Backend for the native app (`com.silentvoix.backend`) | Java 21, Spring Boot 4, PostgreSQL on Neon | Maven |

Each project is opened and built on its own, not from the repository root.

## Build and test

Both projects ship their build wrapper, so neither Gradle nor Maven needs to be installed:

```bash
(cd android && ./gradlew testDebugUnitTest lintDebug assembleDebug)   # JDK 17+, Android SDK
(cd backend-java && ./mvnw verify)                                    # JDK 21+, Docker (Testcontainers)
```

GitHub Actions (`.github/workflows/ci.yml`) runs the same commands on every pull request and push to
`main`, as two checks: **Backend (Maven)** and **Android (Gradle)**.

Run locally:

```bash
cd backend-java && ./mvnw spring-boot:run          # listens on 8081; reads backend-java/.env
curl http://localhost:8081/api/v1/health

cd android && ./gradlew assembleDebug              # talks to the Render backend
./gradlew assembleDebug -Psilentvoix.backendBaseUrl=http://localhost:8081   # with adb reverse tcp:8081 tcp:8081
```

The first Android build needs network: the `downloadGestureModel` task fetches the MediaPipe model
(pinned URL + SHA-256).

## Architecture

The app talks only to the backend over REST (HTTPS, or HTTP to localhost/10.0.2.2 in debug builds).
Only the backend connects to the database.

Both projects follow the same layering, each layer depending only on the one below, and the logic
layer on repository *interfaces*:

| Layer | Backend | Android |
|---|---|---|
| User | `*Controller`, `AuthInterceptor` | Compose screens in `ui/` (stateful `*Screen` + stateless `*Content`) |
| Logic | `*Service` | `*ViewModel` and pure rules in `domain/` |
| Repository | `*Repository` interfaces, `Jdbc*Repository` | interfaces in `domain/`, implementations in `data/` |

## Deployment

The backend runs at <https://silentvoixapp.onrender.com> (Render web service, Docker, root directory
`backend-java`; free instance that sleeps when idle) on Neon PostgreSQL. Render deploys `main` on every
push that touches `backend-java/`. Its settings live in the Render dashboard and are listed in
[`backend-java/README.md`](backend-java/README.md). The Android app uses this URL by default.

## Status: Phase 1

- **Backend**: `GET /api/v1/health` (database readiness and schema version); Flyway migrations run at
  startup; e-mail + password accounts with session tokens, user/admin roles, admin endpoints (accounts,
  lock/unlock, grant/remove admin, feedback inbox) and feedback. Configured through environment
  variables (`backend-java/.env.example`).
- **Android**: adaptive Vietnamese UI with sign-in/register, opening on a home dashboard. Tabs:
  Trang chủ / Dịch / Nói / Lịch sử / Cài đặt, plus Quản trị for admins.
  - Dịch: on-device gesture recognition (CameraX + MediaPipe's stock gesture model, 7 gestures; not yet
    Vietnamese Sign Language) with the hand's skeleton drawn over the preview.
  - Nói: type or tap a phrase and the phone speaks it (TextToSpeech, Vietnamese) and shows it full-screen;
    Nghe turns the other person's speech into text (on-device `SpeechRecognizer`, nothing stored).
  - Lịch sử and the home dashboard (stats, 7-day chart, streaks and milestones) come from history kept
    on the device (Room); settings and saved phrases use DataStore.
  - Settings shows the account and a feedback form; the admin tab manages accounts, feedback and
    server status.
