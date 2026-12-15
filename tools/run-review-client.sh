#!/usr/bin/env bash
# Run inside xvfb-run so the video records the real Minecraft window, not a reconstruction.
set -uo pipefail
recorder=''
finish() {
  if [ -n "$recorder" ]; then
    kill -INT "$recorder" 2>/dev/null || true
    wait "$recorder" 2>/dev/null || true
  fi
}
trap finish EXIT INT TERM
command -v ffmpeg >/dev/null 2>&1 || { echo 'Actual-window recorder missing' >&2; exit 1; }
if command -v ffmpeg >/dev/null 2>&1; then
  ffmpeg -hide_banner -loglevel warning -f x11grab -framerate 12 -video_size 1600x1000 \
    -i "$DISPLAY" -an -vf scale=1280:-2 -c:v libx264 -preset ultrafast -crf 29 \
    -pix_fmt yuv420p -y package-review.mp4 > package-video.log 2>&1 &
  recorder=$!
fi
./gradlew runClient --no-daemon --console=plain
