# Naturalise Android — API protocol design

The Android app is **offline-first** through v0.3. When the Naturalise API (sibling `HumanOrAI` repo, `apps/api/`, Hono + Bun) is back online, this document is the contract Android consumes. Everything here is forward-compat with the existing extension + web clients — no breaking changes to those.

The TS source-of-truth lives in `apps/api/src/routes/`. Wherever this document references an endpoint that already exists, the existing implementation wins on schema disputes.

## Conventions

- **Base URL**: `https://api.naturalise.app` once a public host is back up. Until then, debug points at `http://10.0.2.2:3000` (emulator loopback).
- **Auth**: `Authorization: Bearer <jwt>` on every authenticated call. JWTs are issued by the existing `packages/core/issueSessionJwt` flow.
- **JSON only**. UTF-8. No XML, no protobuf.
- **Errors**: every error response is `{ "error": "<machine_code>", "detail"?: "<human_readable>" }`. HTTP status follows REST (400/401/404/409/429/500).
- **Idempotency**: `POST /v1/round/:id/guess` is already idempotent on `roundId`. Reuse that pattern for any new write endpoint (`POST /v1/challenges/:id/play`, etc.).
- **Versioning**: `/v1/` prefix today. Bump to `/v2/` only if a breaking change is unavoidable; otherwise add optional fields.

## v0.4 — Auth + humanizer

These are needed the moment the Android app gains a sign-in screen.

### POST /v1/auth/request

Existing. Sends a magic link email.

Request:
```json
{ "email": "user@example.com" }
```

Response 200: `{ "ok": true }`. No enumeration leak.

### GET /v1/auth/verify?t=<token>

Existing HTML form (XSS-safe, no state mutation). Android doesn't call this directly — the magic-link email opens the browser, which POSTs to `/v1/auth/consume`. For Android, prefer **App Links** so the deep link opens the app and Android POSTs the consume call itself.

### POST /v1/auth/consume

Existing. Atomically consumes the token, upserts the User, returns a JWT.

Request:
```json
{ "token": "<one-time-token>", "consentVersion": "v1" }
```

Response 200:
```json
{
  "jwt": "<long-lived-bearer>",
  "user": {
    "id": "uuid",
    "email": "user@example.com",
    "displayName": "string|null",
    "credits": 100
  }
}
```

Android stores the JWT in `EncryptedSharedPreferences`.

### POST /v1/humanize

Existing. The core humanize endpoint the Chrome extension calls.

Request:
```json
{
  "text": "string",
  "page_url": "string|null",
  "page_title": "string|null",
  "tone": "neutral|warm|crisp|...",
  "length": "shorter|same|longer",
  "voice_sample": "string|null",
  "mode": "fast|deep",
  "session_id": "uuid"
}
```

Response 200:
```json
{
  "humanized_text": "string",
  "notes": "string",
  "cost_usd": 0.0012,
  "duration_ms": 880,
  "model": "claude-sonnet-4-6",
  "passes": 2,
  "audit_bullets": ["replaced 'tapestry'", "broke parallelism in para 2"]
}
```

Android's editor screen calls this on every "Humanize" tap.

### POST /v1/humanize/feedback

Existing. Fire-and-forget thumbs.

Request:
```json
{ "humanize_id": "uuid", "rating": "up|down", "edited_text": "string|null" }
```

Response 200: `{ "ok": true }`.

## v0.5 — Leaderboard + Mubit memory

### GET /v1/leaderboard?limit=N

Existing. Already auth-optional (60s public cache for anonymous, no-store for authed). Returns:

```json
{
  "entries": [{ "rank": 1, "name": "Anonymous #1a2b", "score": 12.4 }],
  "you": { "rank": 142, "score": 8.1, "onBoard": false }
}
```

Android Home shows top 5 + the `you` row when authed.

### GET /v1/memory

Currently an HTML page (`apps/api/src/routes/memory.ts`). Add a JSON sibling:

### GET /v1/memory.json — **new**

Request: empty (auth required).

Response 200:
```json
{
  "mubitEnabled": true,
  "contextBlock": "<string with retrieved lessons + voice samples>",
  "contextBlockChars": 4321,
  "recalledAt": "2026-06-13T18:00:00Z"
}
```

Mirrors the existing `recallHumanizerContext` call but returns JSON. Android Memory screen consumes this.

### POST /v1/memory/wipe

Existing. Returns `{ "ok": true }`.

## v0.5 — Beat-the-room stat

Per-item aggregate so the reveal can show "73% got this right".

### POST /v1/items/:itemId/seen — **new**

Idempotent per `(sessionId, itemId)`. Increments a `seen` counter; doesn't authenticate.

Request:
```json
{ "session_id": "uuid", "correct": true }
```

Response 200:
```json
{ "seen": 4012, "correct": 2940, "correct_pct": 73 }
```

Anonymous-friendly. Single DB upsert, cached aggregate served from a Redis key. Stat survives without auth — important for app onboarding flow.

## v0.6 — Custom challenge links

The biggest organic-growth feature. A user pastes text → server stores it → URL is shareable.

### POST /v1/challenges — **new**

Auth required. Submitter takes the heat on content policy (rate-limited, content-flagged via Mubit).

Request:
```json
{
  "body_text": "string (1..1500 chars)",
  "claimed_source": "human|ai|unknown",
  "topic": "tweet|poem|...",
  "note": "string|null"
}
```

Response 200:
```json
{
  "challenge_id": "c-9a3b4f",
  "share_url": "https://naturalise.app/c/c-9a3b4f"
}
```

Server-side: generate short ID (8 base32 chars), persist, return.

### GET /v1/challenges/:id — **new**

Public read.

Response 200:
```json
{
  "challenge_id": "c-9a3b4f",
  "body_text": "string",
  "claimed_source": "human|ai|unknown",
  "topic": "tweet",
  "created_at": "2026-06-13T18:00:00Z"
}
```

### POST /v1/challenges/:id/play — **new**

Records a player's guess on a custom challenge. Anonymous-friendly. Idempotent per `(sessionId, challengeId)`.

Request:
```json
{ "session_id": "uuid", "chosen_label": "human|ai" }
```

Response 200:
```json
{
  "correct_label": "ai",
  "your_choice": "human",
  "is_correct": false,
  "plays": 142,
  "humans_chosen_pct": 32
}
```

Deep linking: `https://naturalise.app/c/<id>` opens the website (which deep-links into Android via App Links).

## v0.6 — Daily set integrity

Currently Android generates the daily queue locally from the bundled `assets/items.json` and a `LocalDate.toEpochDay()` seed. This guarantees "same set for everyone" *only if* every device has the same bundled content. The moment we update content via an APK release without coordinating, players see different sets on the same day. The server fix:

### GET /v1/daily/:date — **new**

`:date` in `YYYY-MM-DD`. Public, cached one day per date.

Response 200:
```json
{
  "date": "2026-06-13",
  "item_ids": ["h-bierce-optimism", "ai-marriage-essay", "..."]
}
```

Android falls back to local seeding if the call fails. Item IDs must already exist in the bundled or downloaded content set — the API doesn't ship new items via this endpoint.

## v0.7 — Content sync (multi-model AI corpus)

Today's bundled `items.json` is frozen at build time. To rotate content without an APK release:

### GET /v1/items?since=<isoDate> — **new**

Returns items added or modified since `since`. Capped at 200 per call (paginate with `?cursor=`).

Response 200:
```json
{
  "items": [
    {
      "id": "ai-2025-12-abc",
      "topic": "tweet",
      "bodyText": "string",
      "source": "ai",
      "provenance": {
        "kind": "ai",
        "model": "claude-opus-4-7",
        "recipe": "blatant-ai",
        "dominantTellId": "tapestry-cluster",
        "evidence": ["intricately woven", "sacred tapestry"]
      }
    }
  ],
  "next_cursor": "string|null"
}
```

Android: download → merge into local SQLite (Room) cache → next session uses the larger pool. Background-only via `WorkManager`.

## v0.8 — Achievement sync

Local achievements work fine until users want cross-device continuity.

### POST /v1/achievements/sync — **new**

Auth required.

Request:
```json
{ "unlocked": ["first_correct", "streak_5"], "last_synced_at": "2026-06-12T00:00:00Z" }
```

Response 200:
```json
{
  "unlocked": ["first_correct", "streak_5", "daily_first"],
  "synced_at": "2026-06-13T18:00:00Z"
}
```

Server-merges local + server-known set, returns the union. Android writes the union back to local store. No conflict resolution needed — set union is monotonic.

## Cross-cutting

### Rate limiting

Mirror the existing `perIpRateLimiter` (300 rpm) + `perSessionRateLimiter` (60 rpm) for any new auth-required endpoint. Anonymous endpoints (`/v1/items/:id/seen`, `/v1/challenges/:id`, `/v1/leaderboard`) get IP-only.

### CORS

`/v1/humanize` already CORS-allows `chrome-extension://` + the staging Fly host. Add the Android app's webview origin if we ever embed a webview (currently we don't).

### Bearer vs cookie

- **Bearer** for Android (and the Chrome extension). All examples above.
- **Cookie** for the web. Same JWT; the cookie middleware fishes it from `Cookie:`. No code changes needed on the API.

### Schema discipline

When adding fields to existing responses, **add optional**, never remove. The Chrome extension and web are running against the same API and lag in update cycles. Removing or renaming breaks them.

## Implementation order, when the API is back

1. **JSON twins** for HTML pages Android wants: `/v1/memory.json`.
2. **Beat-the-room**: `/v1/items/:id/seen`. Single endpoint, no auth, big impact.
3. **Daily integrity**: `/v1/daily/:date`.
4. **Challenge create/get/play**: 3 endpoints, the biggest organic-growth feature.
5. **Content sync**: `/v1/items?since=`.
6. **Achievement sync**: lower priority — local works.

Auth + humanizer endpoints are already in place from the Chrome extension build. Android can adopt them in v0.4 without any server work.
