# Home balloon, historical backdrop and source cleanup

## Scope

- Keep selected-A home text/buttons and the full BL startup sequence.
- Restore only the historical home background. At base `2adde27`, `MainMenu`
  implements `DashboardScreen`, not `AtmosphereScreen`; `MenuBackgroundMixin`
  calls `MenuBackground.drawDashboard`, which routes to `MenuScene.draw`.
  Removing the selected-A foreground `BrandMark.backdrop` exposes exactly that
  existing dark/red diagonal/wave renderer. No home photo wallpaper is restored.
- Replace the right flat mark with an inflated foil **BL-shaped** balloon. The
  foil is generated from the existing traced BL contours; no third-party art.
  Native buttons retain input priority. Transparent letter counters don't grab.
  Drag, release inertia, spring return, double-click pop, fragments, replacement
  rising from below, close/reopen reset, resize reset and reduced motion supported.
- ClickGUI appearance, settings layout, GUI-only photo behavior and startup stay
  unchanged. GUI replacement waits for the old client supplied in a later turn.
- No website changes. No verified Helium footage was found; this is an original
  implementation of the requested behavior, not a claimed visual reproduction.

## Cleanup actually applied

- Removed obsolete CFR diagnostics across the client and 2,136 unused, duplicate
  or same-package imports. Executable bodies are not rewritten by the hygiene tool.
- Renamed 94 ambiguous feature implementation classes across automation, combat,
  Donut, gameplay, render and brightness. AST type/constructor/static references,
  the fixed factory allowlist and test references updated; package boundaries and
  module/settings/profile identities retained. Exact old→new map:
  `docs/SOURCE-CLASS-RENAMES.json`.
- Renamed background texture/cache/motion fields and clarified the brightness
  host/mode lifecycle. Existing lifecycle regressions retained.
- Kept source contracts separate from implementations rather than randomly moving
  packages and risking mixin/resource/reflection breakage.
- Archived the obsolete root compiler-recovery diary under `docs/history`, added
  a root source/build map, and excluded local recordings/runtime state from Git.
- Added a repeatable dependency-free source hygiene gate to the real-client CI.

**Not a claim of complete deobfuscation.** Short-name helper classes, nested types,
methods and locals still remain. This is a broad cleanup pass, not proof that all
recovered code is idiomatic, secure, or functionally verified. No blanket renaming
of unknown helpers, mixin targets or saved configuration keys was attempted.

## Verification

`python3 tools/verify_source_refactor.py` compares 1,531 existing Java main/test
files with base `0e8d547`: executable tokens match modulo the documented renames,
imports/comments/whitespace. The three intentional exclusions are MainMenu, its
opt-in appearance review, and the manually clarified brightness implementation.
This check does not claim original recovered logic is correct. Six Python tool
regressions pass. An additional JUnit test checks all 94 renamed implementations
still resolve to their original public contracts without initializing Minecraft.

New JUnit balloon tests cover hit testing, throw/return, burst/replacement, drag vs
click distinction, stale velocity, resize/lifecycle reset, reduced motion and
extreme inputs. The live-client review adds seven balloon input/capture scenes
while retaining all 23 existing startup/home/GUI/photo/settings scenes. The encoder
checks actual framebuffer foil disappearance/reappearance, pointer displacement,
return/reset positions and the historical dark background.

Final source **`971de52c53f18680764e071e8b4e5f8c66906649`** passed:

- Java 21 build and **95 JUnit tests: 94 passed, 1 Windows-only skip on Linux**.
- **30 real-client scenes**, including 7 balloon interactions plus all 23 retained
  startup/home/GUI/photo/settings scenes.
- Actual foil pixels: home **4,448**, popped **209**, replacement **4,435**;
  real pointer displacement, spring return and lifecycle reset passed.
- **529 actual framebuffer samples**, original timing; **96.28 seconds, 1280×800**
  MP4 fully decoded after download.
- Linux appearance CI **52799662960: SUCCESS**; Windows lyrics CI
  **52799662931: SUCCESS**.
- JAR ZIP integrity, Fabric version and required balloon asset passed. The live run
  is the development client, not a separately launched remapped JAR. No physical-GPU
  FPS or complete multiplayer/world-feature verification is claimed.
- Remaining short top-level filenames (including digit names): **298**, down from
  **392**. Nested/helper methods and locals are not claimed fully deobfuscated.

[Actual client video](https://drive.google.com/file/d/1-IEGnwr63DSH1wFZHvIsL4fgP7nsgALA/view) ·
[JAR + exact source + video + evidence bundle](https://drive.google.com/file/d/1C18LOO992tGf5fCv8Vr3X-iP3qaJEruz/view)

Full receipt: `docs/BALLOON-TEST-RECEIPT.json`. Drive byte sizes/MD5 checksums match
local originals; upload did not change sharing permissions. Previous selected-A
success remains historical and was not reused as proof of this revision.
