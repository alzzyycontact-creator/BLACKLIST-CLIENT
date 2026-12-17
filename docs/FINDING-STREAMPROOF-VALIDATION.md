# Finding / StreamProof validation — code 16ee861

## Release decision

**Testable beta candidate, not a verified stable public release.** Targeted scan and routing bugs are fixed and exercised in an actual Minecraft client. Windows/OBS/Discord recording and privacy exclusion are NOT verified. StreamProof remains fail-open: if its native overlay cannot start or fails, client visuals render normally. Do not use the module as a guarantee against disclosure.

Code: `16ee8614aee31b4352c4466bdb3afc8208facb0a`, branch `arena/904e3f0c-blacklist-client`.

## Implemented fixes

- Wired `ScanBudget.beginTick()` into the actual module tick dispatcher. Previously the first 3 ms deadline expired and was never reset by any caller, leaving participating scanners stalled for the rest of the session.
- Assigned independent equal cooperative slices to active Finding modules (3 ms divided by active module count). Early scanners no longer consume a shared deadline that permanently starves later scanners. The slice begins on first budget check, not before unrelated tick work.
- Base Finder now walks at most four queued loaded chunks per tick, retains previous published findings until a pass completes, and merges storage groups through bounded neighbouring coordinate lookups instead of pairwise scans over all storage hits.
- BlockESP resumes within a section/chunk, checks its slice every 256 visited cells, processes at most 4,096 cells per tick, rejects irrelevant section palettes, and caches the per-block classification. Departed chunks are pruned. Retained hits are capped at 65,536 with an explicit capped status. Default draw cap is 1,024; maximum setting is 8,192. It is not a nearest-first sorting guarantee. A capped scan is deliberately incomplete and must not be interpreted as proof that no other blocks exist.
- Cave Analyzer lava/gravel overlays now share a resumable within-chunk walk, checking every 64 cells with a 2,048-cell/tick work ceiling and a cooperative 0.6 ms local deadline. Previously a deadline outside a whole-chunk scan could not bound the work inside it. Partial chunk results are not published.
- Routed BaseModule's independent world batch through the StreamProof effects layer, and made WorldGfx honour render colour/depth overrides instead of writing directly to the game framebuffer. Kept this independent of the shared gizmo flush to avoid drawing the same gizmos twice.
- Finder world/HUD drawing now honours runtime activity rather than merely the saved enabled preference.
- Fixed the ported diagnostics mod ID and connected actual module/tick timing and render-frame intervals. Measurements are wall-clock observations, not GPU execution times.
- Clarified StreamProof's module description/status and unsupported-platform warning. Added native presented-sequence observability. X11 uses the launcher's explicit display.

**Budget limits:** these are cooperative checks, not a hard scheduler or a universal 3 ms ceiling. Setup, block-entity iteration, notifications, grouping and non-cooperating algorithms can overshoot. Other seed-backed filled-cave/guide checks and worst-case dense chunks still require profiling. Not every Base Finding feature has been comprehensively optimized or tested.

## Final actual-client regression

GitHub Actions quality run **50103580301**, job **154481393387**, **SUCCESS** (5m32s):
https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/50103580301

- JUnit: **122 tests, 121 passed, 1 skipped, 0 failures/errors**. Seven new tests cover budget expiration, next-tick recovery, independent fair shares, invalid counts, allowance restoration and nanoTime wraparound.
- Actual Minecraft 1.21.11, Linux software OpenGL/llvmpipe, 1568×884 framebuffer, disposable local flat world. No remote server connection or server verdict.
- Four enabled modules: Base Finder, Sus Chunk Finder, Cave Analyzer, BlockESP. After 20 seconds all remained runtime-active; synthetic client-only fixtures yielded **1 base**, **6 BlockESP blocks**, and **2 lava/gravel surface markers**.
- View distance 2, BlockESP radius 1, Base Finder rescan 1 second / max Y 320; other tested scanner settings default. Fixtures are deliberately small. This is not a flight, high-radius or dense-server stress benchmark.
- Continuous review screenshots disabled during the scan timing windows. A 6-second disabled baseline is followed by a 20-second enabled observation, not randomized and not an old-build/new-build A/B.

| Observation | Modules off | Four finders on |
|---|---:|---:|
| Module-dispatch ticks | 125 | 400 |
| Dispatch mean | 0.0768 ms | 0.6474 ms |
| Dispatch maximum | 2.1039 ms | 19.6051 ms |
| Real render-frame intervals | 64 | 167 |
| Mean frame interval | 93.6252 ms | 119.4348 ms |
| Maximum frame interval | 240.8529 ms | 212.4260 ms |

Enabled per-module tick observations (400 calls each):

| Module | Mean | Maximum |
|---|---:|---:|
| Base Finder | 0.0462 ms | 11.4883 ms |
| Sus Chunk Finder | 0.0691 ms | 6.4253 ms |
| Cave Analyzer | 0.4415 ms | 19.4816 ms |
| BlockESP | 0.0245 ms | 1.8274 ms |

Tick measurements include first-use/JIT/setup/notifications, not world rendering. Slow software-renderer frame intervals remain real: enabling the finders still adds rendering work. These results do NOT establish that lag is eliminated, predict hardware FPS, or establish a specific percentage FPS improvement over the previous build.

The existing Fake Player lifecycle, profile ceilings/preference restoration, real frame timing, warning/quarantine/recovery, local 12-player crowd, terrain-cache replay and four procedural render scenes also passed on the final code in this run.

## StreamProof evidence

The live test started a real picom compositor on the **game's display :100**, not the outer CI shell's display :99. Earlier red attempts correctly stopped because no compositor owned the game's display. Those failed attempts were not counted as privacy passes. The final X11 overlay was created, shown and had **actually presented frame 29** before the hidden-frame sample was requested.

A bright magenta BaseModule/WorldGfx marker was rendered in front of the camera. The final workflow decoded the actual game framebuffer screenshots and asynchronously read-back overlay images, and checked matching marker colours:

| Image / state | Marker pixels |
|---|---:|
| Game framebuffer, StreamProof off | 45,728 |
| Game framebuffer, Hide Everything | **0** |
| Separate overlay, Hide Everything | **45,796** |
| Game framebuffer, Keep Visuals | 45,728 |
| Separate overlay, Keep Visuals | 0 |
| Game framebuffer, disabled again | 45,728 |

The difference in overlay count is tolerated raster/composition detail, not an exact whole-image equality test. Hide Everything, Keep Visuals and disable lifecycle assertions all passed. Visible, hidden and hidden-overlay screenshots were opened for visual inspection: the marker disappears from the game framebuffer and remains in the separate overlay. The overlay image contains transparency (88% transparent in the sampled dump); black in a viewer background does not mean an opaque black overlay.

**This verifies this GL routing path and native X11 presentation. It is NOT an OBS recording, not exhaustive leak testing of all modules or HUDs, and not verification of Windows WDA_EXCLUDEFROMCAPTURE, Discord, XWayland/KWin, display capture, resizing/fullscreen transitions or failure-time privacy.** The tested Linux backend explicitly reports `display capture exclusion=false`; full-desktop capture can include the overlay. Keep Visuals intentionally leaves world effects in capture.

## Adjacent broad regressions

On application code `07caab0` (before later diagnostics, native-display and opt-in regression additions):

- Package run **50100433470**, SUCCESS: production JAR and actual-client package/Glass/Sky/expanded-render regression workflow.
- KillFX run **50100433810**, SUCCESS: actual local-death showcase workflow, 24 effect entries.

These are adjacent-code evidence, not claims that those workflows were rerun on 16ee861. Final 16ee861 quality run independently rebuilt/remapped the distribution and reran the quality regressions listed above.

## Distribution integrity

`BlackList-0.0.1-finding-16ee861.jar` — **29,434,126 bytes**

SHA-256: `9e596faafdeaa7c253c9e454707f28261a16f06805de35d7fd196ef545cb374b`

MD5 (Drive transfer check): `ef079d5c957bec69e9c4b11d37e15434`

The JAR was recovered from the final successful build's three ordered Git blob chunks, SHA-256 matched the CI value, and ZIP structure was checked. The evidence bundle contains the report, actual screenshots, module/frame diagnostics, JUnit XML and raw build/client logs. No generated binaries are committed to Git.

Recovery references for final run:

- JAR chunks: `884948967fb02fd3b56fe5d0c3058402c0ee2f5e`, `b3630cfa9173cc4c119d40e318058d78bd7a50f7`, `5c219909ada48a920d1efa9876db2c6ccec76449`
- Client log: `d6569a287f6e07edf7345ce51e299ba364213676`
- JUnit tar: `97b5bbdc16bf6785e2e8ae690249166f59cbed20`
- Screenshots tar: `d5ef516b75eb8f5860ff4c73c2f9d1df0e7e4082`
- Baseline diagnostics: `5036379355dda48f99d807682d9404f9c847681d`
- Enabled diagnostics: `f0a10503b8f7b5f6c8077dcd4d44829965fab12a`
- Pixel validation: `d923b7a593ae8ce8ac3132fa13b8be43261df61f`

## Before any stable public release

1. Record OBS game/window/display capture and Discord on the actual Windows machine; check menus, finder HUD/world markers, hand/scene changes and notifications. Verify fullscreen, resize, alt-tab, reconnect, resource reload, unsupported modes and overlay failures. Never infer privacy from an enabled toggle.
2. Stress large view/range, rapid chunk loading/unloading, dense block/entity builds, all selected finder combinations and seeded-guide/filled-cave paths; measure rendering as well as tick CPU. Run sustained sessions for heap/thread/cache growth and world-switch worker isolation.
3. Validate ordinary hardware rendering, supported mod combinations and authorised remote-server behaviour; there is no server-side verification here.
4. Complete distribution/license, asset provenance and security review. An automated build or existing LICENSE file alone does not establish permission to redistribute every recovered component.

Until those checks are complete, distribute only as an explicitly labelled beta with the above limitations, not as “all bugs fixed”, “no lag” or “guaranteed stream proof”.

## Drive delivery

Uploaded to the existing project folder; returned sizes and MD5 hashes matched local files:

- JAR: https://drive.google.com/file/d/1aVwR9LfmGPYyhGxE8SWCjVsxsXPjx6A4/view — 29,434,126 bytes, MD5 `ef079d5c957bec69e9c4b11d37e15434`.
- Report/screenshots/evidence ZIP: https://drive.google.com/file/d/1GjQTjqTmbs0c-mtw26VoIwZupxWzqA3A/view — 6,613,027 bytes, MD5 `b63fb9938313437c1385d25979b7f8a2`.

Existing files and sharing permissions were left unchanged.
