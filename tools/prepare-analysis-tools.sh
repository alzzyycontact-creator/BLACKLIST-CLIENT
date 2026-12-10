#!/usr/bin/env bash
# Fetch reference tool sources into ignored local cache. Does not execute them.
set -euo pipefail
root="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
mkdir -p "$root/.cache/tools"
fetch() {
  local name="$1" repo="$2" revision="$3" dest="$root/.cache/tools/$1"
  if [[ ! -d "$dest/.git" ]]; then
    git init -q "$dest"
    git -C "$dest" remote add origin "https://github.com/$repo.git"
  fi
  git -C "$dest" fetch --depth 1 origin "$revision"
  git -C "$dest" checkout --detach FETCH_HEAD
  [[ "$(git -C "$dest" rev-parse HEAD)" == "$revision" ]]
}
fetch vineflower Vineflower/vineflower b8273988af850e8cfb234ca08d129058502b032f
fetch deobfuscator java-deobfuscator/deobfuscator e7b6eba9bfc8962968c5eb94c1588f30e309b1e1
fetch recaf Col-E/Recaf 5123bf2820fa16754db4a7e9d6037b1eacf32d3c
printf '%s\n' 'Sources downloaded. A JDK and project-specific build dependencies are still required.'
