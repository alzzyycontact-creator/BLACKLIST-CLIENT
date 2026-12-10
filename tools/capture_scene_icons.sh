#!/usr/bin/env bash
# Crop screenshots captured by -Dblacklist.smoke.mainMenu=true at the authored
# idle pose (tick 42). Requires the standard 854x480 virtual-display screenshots.
set -eu
source_dir=${1:?Pass the directory containing menu-scene-*.png screenshots}
out=src/main/resources/assets/blacklist/textures/gui/emotes
for scene in bl_throne cloud_sleep hover chill_bench bl_wings moon_seat desk_vibe portal_lean floating_crown campfire_rest; do
    convert "$source_dir/menu-scene-$scene.png" -crop 180x180+655+225 +repage -filter Lanczos -resize '192x192!' "PNG32:$out/$scene.png"
done
