# Naturalise Android — Roadmap

## v0.1 — Standalone quiz ✅

Single quiz screen, scoring + streak persistence, signed AAB. Shipped.

## v0.2 — Actually a game (in progress)

- Onboarding flow (3 pages, first-launch only)
- Home screen with mode entry points
- Stats screen (personal best, accuracy, by-topic breakdown)
- Daily challenge — 10 deterministic items per day, same for everyone

## v0.3 — AI tells library + retention + virality (shipped)

- Tells library + after-reveal hint card with evidence chips
- Settings, haptics + sound, daily push notification, interactive onboarding, Wordle-style share text
- Day-streak + streak freezes (one earned per 7-day milestone, auto-burned to fill 1-day gaps)
- 12 named achievements + AchievementBus → snackbar on unlock
- Hard mode (locked behind top streak 10) — heuristic filter on longer / fewer-evidence items
- Image share card via Compose `rememberGraphicsLayer` → FileProvider → ACTION_SEND
- Tablet / landscape — content capped at 720.dp width and centered
- Play Store title resource + `SCREENSHOTS.md` capture guide + `scripts/capture-screenshots.sh`
- Full API protocol designed in `API_PROTOCOL.md` ready for v0.4+

## v0.4 — Humanizer client (when the Naturalise API is back)

- Magic-link sign-in via `/v1/auth/extension-token` handoff pattern
- JWT in `EncryptedSharedPreferences`
- Humanize editor → calls `POST /v1/humanize`, renders cleaned text + audit bullets
- Recent humanizations stored locally
- Voice sample setting attached to every call

## v0.5 — Social + Mubit

- Live leaderboard against `GET /v1/leaderboard`
- Share-your-score image card → Android share sheet
- Mubit memory screen — port of the web `/memory` view
- Friend challenges (deferred to v0.6, needs backend additions)

## Cross-cutting

- Settings screen (theme override, haptics, sounds, reset progress)
- Sound + haptic feedback on guess
- Refined launcher icon
- Larger bundled content set when API regenerates it
- Crash reporting before real-user traffic

## Decisions locked

- **Educational layer (v0.3) ships before humanizer (v0.4).** API is down, no calendar cost to going local-first.
- **Free forever for now.** No monetisation slot in the roadmap until usage justifies it.
