# Naturalise Android

Standalone Android client for the Naturalise (formerly HumanOrAI) Human-or-AI quiz. Pure offline app — no network, no auth, no server. Bundled content set ships in `app/src/main/assets/items.json`.

Pair project to [`HumanOrAI`](../HumanOrAI). The scoring formula here is a hand-port of `packages/core/src/engine/scoring.ts` in that repo. Keep them in sync if either side moves.

## Stack

- Kotlin 2.0 + Jetpack Compose (Material 3)
- AGP 8.7, compileSdk 35, minSdk 26
- Preferences DataStore for personal-best + streak persistence
- Kotlinx Serialization for the bundled content set

## Open in Android Studio

1. **File → Open** → select this repo's root.
2. Let Gradle sync (first run downloads the Gradle wrapper).
3. Pick an emulator or plug in a phone.
4. **Run ▶**.

If Android Studio prompts to set up the Gradle wrapper, accept — this repo doesn't commit it.

## Build from the command line

```
./gradlew assembleDebug
```

Output APK: `app/build/outputs/apk/debug/app-debug.apk`. Sideload to a real device with `adb install`.

## Run tests

```
./gradlew test
```

The scoring formula has a JUnit test that mirrors the cases in the TS source-of-truth (`packages/core/src/engine/scoring.test.ts` in the paired repo).

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── assets/items.json          # bundled quiz content
├── kotlin/dev/naturalise/quiz/
│   ├── MainActivity.kt
│   ├── data/                  # ContentRepository, Item, Provenance, StatsStore
│   ├── quiz/                  # QuizViewModel, QuizScreen, RevealView
│   ├── score/Scoring.kt       # port of TS scoreGuess
│   └── ui/Theme.kt
└── res/                       # themes, strings, backup rules
```

## Updating the content set

The bundled `items.json` is small (16 items) and the AI side is placeholder text — quick to demo the flow, not the real Naturalise content. To regenerate from the paired repo's seed data and recipes:

1. In `HumanOrAI/`, run the export script (when written): `bun scripts/export-android-items.ts > /path/to/naturalise-android/app/src/main/assets/items.json`.
2. Rebuild the APK.

## v2 (when the API comes back)

- Slot a network source into `ContentRepository.loadAll()` behind the same signature.
- Add `AuthRepository` + JWT storage in `EncryptedSharedPreferences`.
- Wire scoring to the server response of `POST /v1/round/:id/guess`; keep local `scoreGuess` as optimistic preview.
- Add a Leaderboard screen against `GET /v1/leaderboard`.
