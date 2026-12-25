#!/usr/bin/env bash
# Records the real Minecraft framebuffer during the guided TourSmoke run
# (-Dblacklist.smoke.tour=true -Dblacklist.smoke.review=true). Samples the
# post-GuiRenderer framebuffer 20x/s with wall-clock timestamps; X11 root
# capture can be entirely black under llvmpipe/Xvfb, so it is never used.
set -euo pipefail
command -v ffmpeg >/dev/null 2>&1 || { echo 'Tour encoder missing' >&2; exit 1; }
./gradlew runClient --no-daemon --console=plain
python3 - <<'PY'
from pathlib import Path
base = Path('run/screenshots/review-frames')
rows = [line.split('\t') for line in (base/'timestamps.tsv').read_text().splitlines()]
queued = len(rows)
while rows and not (base / rows[-1][1]).is_file():
    rows.pop()
assert len(rows) > 30, f'Only {len(rows)} actual frames captured'
if len(rows) != queued:
    print(f'Omitted {queued - len(rows)} unwritten shutdown-tail frame(s)')
with (base/'frames.concat').open('w') as out:
    for i, (stamp, name) in enumerate(rows):
        assert (base/name).is_file(), f'Missing actual framebuffer {name}'
        duration = (int(rows[i+1][0]) - int(stamp)) / 1e9 if i+1 < len(rows) else .1
        out.write(f"file '{name}'\nduration {duration:.6f}\n")
    out.write(f"file '{rows[-1][1]}'\n")
total = (int(rows[-1][0]) - int(rows[0][0])) / 1e9
print(f'Recording {len(rows)} actual rendered frames over {total:.1f}s with original wall-clock timing')
PY
ffmpeg -hide_banner -loglevel warning -f concat -safe 0 \
  -i run/screenshots/review-frames/frames.concat -an -vf "scale=1280:-2" \
  -fps_mode vfr -c:v libx264 -preset fast -crf 23 -pix_fmt yuv420p \
  -y tour.mp4 > tour-video.log 2>&1
ffprobe -v error -show_entries format=duration -of csv=p=0 tour.mp4
