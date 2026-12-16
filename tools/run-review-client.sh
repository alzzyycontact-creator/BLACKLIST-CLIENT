#!/usr/bin/env bash
# Records the real Minecraft framebuffer. X11 root capture can be entirely black
# under llvmpipe/Xvfb despite successful OpenGL rendering; never deliver it as proof.
set -euo pipefail
command -v ffmpeg >/dev/null 2>&1 || { echo 'Review encoder missing' >&2; exit 1; }
./gradlew runClient --no-daemon --console=plain
python3 - <<'PY'
from pathlib import Path
base = Path('run/screenshots/review-frames')
rows = [line.split('\t') for line in (base/'timestamps.tsv').read_text().splitlines()]
# Screenshot writes are asynchronous; shutdown can cancel the final queued
# save after its ledger entry. Omit only an unwritten tail, never an interior gap.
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
print(f'Recording {len(rows)} actual rendered frames with original wall-clock timing')
PY
scale='1280:-2'
if [[ "${JAVA_TOOL_OPTIONS:-}" == *"blacklist.smoke.killfxTour=true"* ]]; then scale='900:-2'; fi
ffmpeg -hide_banner -loglevel warning -f concat -safe 0 \
  -i run/screenshots/review-frames/frames.concat -an -vf "scale=$scale" \
  -fps_mode vfr -c:v libx264 -preset fast -crf 24 -pix_fmt yuv420p \
  -y package-review.mp4 > package-video.log 2>&1
