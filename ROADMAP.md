# Naturalise Android — Roadmap

## v0.1 — Standalone quiz ✅

Single quiz screen, scoring + streak persistence, signed AAB. Shipped.

## v0.2 — Actually a game (in progress)

- Onboarding flow (3 pages, first-launch only)
- Home screen with mode entry points
- Stats screen (personal best, accuracy, by-topic breakdown)
- Daily challenge — 10 deterministic items per day, same for everyone

## v0.3 — AI tells library

Educational layer that makes Naturalise different from generic guess-the-source.

- Tells glossary (em-dash overuse, tapestry cluster, inflated symbolism, rule of three, vague attribution, negative parallelism — ~12 patterns ported from the web `/competition` page and the Wikipedia "Signs of AI writing" guide)
- After-reveal hint that names the dominant tell on AI items
- Pattern-spotting drills (5-item lessons per tell)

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
