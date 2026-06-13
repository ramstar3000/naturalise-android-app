#!/usr/bin/env bash
# Capture Play Store screenshots from a connected Android device or emulator.
# Walks through the planned shots one at a time; you navigate to each screen
# and press Enter to grab the frame.

set -euo pipefail

if ! command -v adb >/dev/null 2>&1; then
  echo "adb not found in PATH. Install platform-tools or add Android SDK to PATH."
  exit 1
fi

if ! adb devices | tail -n +2 | grep -qE '\bdevice\b'; then
  echo "No connected device or emulator. Start one and try again."
  exit 1
fi

OUT_DIR="${1:-./screenshots}"
mkdir -p "$OUT_DIR"

SHOTS=(
  "01-daily-question"
  "02-reveal-with-tell"
  "03-home"
  "04-daily-summary"
  "05-tells-library"
  "06-stats-share-card"
)

PROMPTS=(
  "Navigate to Daily, start a round, stop on a passage."
  "Make a guess; stop on the reveal showing the AI tell card."
  "Tap the wordmark / back to land on Home."
  "Finish a Daily; stop on the Summary with the Wordle grid."
  "Navigate to Tells library; scroll to show 4-6 entries."
  "Navigate to Stats; scroll to reveal the share card."
)

for i in "${!SHOTS[@]}"; do
  echo
  echo "Shot ${SHOTS[$i]}"
  echo "  ${PROMPTS[$i]}"
  read -rp "  Press Enter when ready... " _
  adb shell screencap -p "/sdcard/_naturalise_shot.png"
  adb pull -q "/sdcard/_naturalise_shot.png" "$OUT_DIR/${SHOTS[$i]}.png"
  adb shell rm "/sdcard/_naturalise_shot.png"
  echo "  → saved $OUT_DIR/${SHOTS[$i]}.png"
done

echo
echo "Done. $(ls "$OUT_DIR" | wc -l) files in $OUT_DIR."
