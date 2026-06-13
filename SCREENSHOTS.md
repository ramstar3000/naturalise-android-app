# Play Store screenshots — capture guide

Play Store accepts 2–8 phone screenshots, 16:9 portrait, between 320×0 and 3840×0 px. **Tablet** screenshots are a separate slot (7" and 10") — Google's "tablet-ready" boost prefers you to fill at least the 7" slot. Both slots take JPEG or 24-bit PNG without alpha.

## What to capture, in order

Pick at most 6 — Play Store displays the first 3 prominently. The first three should sell the product cold; the last three add credibility.

1. **Daily round in progress** — passage + Human/AI buttons. The single most important shot. Subject: *the game*.
2. **Reveal with tell card** — green "Correct" bar + the named AI tell card with evidence chips. Subject: *the educational layer*.
3. **Home screen** — wide grid of mode tiles + day-streak chip at top. Subject: *content surface*.
4. **Daily summary with Wordle grid** — share button visible. Subject: *the social hook*.
5. **Tells library** — glossary list of named patterns. Subject: *real catalog, not a quiz toy*.
6. **Stats** — streak + share card preview at the bottom. Subject: *retention loop*.

## Copy overlays

Stack each screenshot under a two-line headline. Keep type at 60–80px so it survives Play Store thumbnail resizing.

| # | Headline                                       |
|---|------------------------------------------------|
| 1 | *Read it. Decide.* / Human, or AI?              |
| 2 | *Every miss teaches a tell.*                   |
| 3 | *Train your eye every day.*                    |
| 4 | *Share your result. Recruit a debater.*        |
| 5 | *A real catalogue of AI's tells.*              |
| 6 | *Watch your streak grow.*                      |

Brand colour for headline backgrounds: `#1B5E3F` (the same green as the theme `primary`).

## Capture, simplest path

1. Open the project in Android Studio, boot an emulator (Pixel 7, API 34 is a good baseline).
2. Run the app.
3. On the running emulator, click the **Camera** icon in the side toolbar for each screen. The file lands in `~/Desktop/Screenshot_*.png` by default (configurable via emulator settings).

## Capture, scripted path

If you'd rather pull screenshots straight off a connected device or emulator:

```
./scripts/capture-screenshots.sh
```

The script walks you through each shot — when you reach the right screen on the device, press Enter and it grabs that frame.

## Compositing the overlay

Three options, listed by effort:

- **Previewed** (https://previewed.app) — paid tool, professional output, includes device frames.
- **Mockuphone** (https://mockuphone.com) — free, gives you device-framed PNGs in minutes.
- **Figma** — free if you already use it. Drop the raw PNG into a frame, add a coloured rectangle + Inter Bold 64px for the headline.

## Tablet shots

If you only have time for one tablet shot, use **Home** in landscape on a Pixel Tablet emulator (API 34). The `widthIn(max = 720.dp)` cap means it'll center cleanly instead of stretching.

## Don't ship without

- All shots at the same aspect ratio (mixing 16:9 and 19:9 looks amateur).
- Headlines large enough to read at thumbnail size (~150px wide on Play Store browse).
- The same device frame across all six. Pick a Pixel 7 and stick with it.
- No personal info — make sure no real email or device name leaks into a status bar capture.
