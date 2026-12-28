# Training, performance and target HUD validation

## Rules

Track four independent stages: **Compiled → Locally triggered → Visually checked → Server verified**.
A stage only passes with evidence; a screenshot request or a unit test is not visual inspection.
Local integrated-world tests are not multiplayer verification. A Linux software-renderer FPS result is not a hardware performance claim.

For a failure, keep the exception, exact settings, reproduction steps and screenshot. Diagnose and retry before removing a feature. Cosmetic render failures suspend only that stage until resource reload; use F3+T to retry and consult `latest.log`.

## Controls

- **Fake Player**: live HP / Alive / Dead status, Respawn now, simulation-time auto-respawn countdown. The respawn action keeps the original spawn location and does nothing while disabled or outside a world.
- **Totem training preset**: mortal, 4 starting HP, no armor, offhand totem, auto-respawn after 9 game seconds. The local totem is consumed once; respawn equips a fresh one.
- **KillFX test preset**: mortal, 20 starting HP, no armor, empty offhand, auto-respawn after 9 game seconds. Enable/configure the existing KillFX module separately. No extra test-arena module is added.
- **Performance**: enable the existing module, then select Light / Balanced / Cinematic. Light caps effect detail, bloom and panel blur at Low and Minecraft particles at Minimal. Balanced caps effects at Medium. Cinematic releases the ceiling; it does not force higher quality than your saved choices. Existing Mobile/Aggressive restrictions still win. Disable Performance to release these temporary caps.
- **Crowd Guard**: checks once per 20 ticks, counts other players within 32 blocks; at 12 players caps effect quality at Low, shared particle-engine occupancy at 512 and expanded geometry at 4,000 quads per effect. Light otherwise caps expanded geometry at 6,000; normal ceiling is 24,000. This is not a global GPU-time budget and does not cover every third-party/vanilla rendering path. Player visibility is not removed.
- **Measurements**: last 240 render-frame intervals, mean milliseconds, nearest-rank p95 and FPS from interval mean. Active even without debug logging. Profile changes and Reset frame measurement start a fresh window. Intervals longer than one second are ignored as pauses. Includes frame limiting and CPU/GPU waits, not isolated GPU time. Compare identical scenes, resolution, cap, mods and warmed-up chunks.
- **TargetHUD**: one shared 224×52 layout across HUD themes, fixed portrait, ellipsized name, distance, numeric HP, restrained trailing HP bar and a separate gold absorption rail. No rotating portrait, orbit particles or equipment row. Existing drag/scale/fade remain. Legacy row-position settings are loaded for compatibility but no longer shown.
- **Render errors**: one standard warning per failed stage per resource generation, naming the stage and F3+T/log guidance. Other stages remain enabled. Notification or cleanup failure is logged without escaping the stage isolation.

## Regression procedure

Run `./gradlew build` with Java 21. The opt-in `Quality and target HUD regression` Actions workflow launches the real client with `-Dblacklist.smoke.review=true -Dblacklist.smoke.qualityReview=true`, creates a disposable world and captures actual framebuffers. It never logs into a remote server. Normal gameplay cannot start this harness without the explicit JVM property.

| Feature | Compiled | Locally triggered | Visually checked | Server verified |
|---|---|---|---|---|
| Fake Player presets/status/respawn | Pass | Totem pop, mortal death, countdown, automatic/manual respawn | Alive/dead controls and countdown screenshots inspected | Not tested; client-only entity |
| Performance profile ceilings/restoration | Pass | Light / Balanced / Cinematic ceiling and preference checks | Measurement panel inspected; profile selector below fold not separately inspected | Not tested |
| Frame intervals / p95 | Pass; 5 unit tests | Real rendered-frame intervals collected | Mean / p95 / sample count panel inspected | Not tested |
| Crowd Guard | Pass | 12 synthetic local players activate/release policy caps | Not inspected in a crowded screenshot | Not tested |
| Isolated render warning | Pass | Single failure probe quarantined; actual resource reload releases it and retry runs | Two-line warning and F3+T / log guidance inspected | Not tested |
| Compact TargetHUD | Pass | Tracked local dummy with controlled HP/absorption values | 14/20 HP + 6 absorption and 2/20 HP screenshots inspected | Not tested |

### Current evidence

Tested code revision: `d986c32ae8361d8b61313f8e7388d4010e8c3a78`.

- [Quality regression run 49873308012](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49873308012): **success**, Java 21 build/remap and **107 tests: 106 passed, 1 skipped, 0 failures/errors**.
- Real Minecraft 1.21.11, Fabric API, ViaFabricPlus and No Chat Reports in an integrated disposable world under Linux llvmpipe. This is not a target-hardware FPS benchmark.
- Actual framebuffer screenshots `review-quality-fake-alive.png`, `review-quality-fake-dead.png`, `review-quality-performance.png`, `review-quality-target.png`, `review-quality-target-low.png`, `review-quality-warning.png` were retrieved and individually inspected. Generated files live under ignored `release/quality/`, not in source control.
- The initial capture harness opened a category list instead of the inspector; it was corrected to use the real inspector path before marking the panels visually checked.
- The initial one-line notification clipped recovery guidance; warnings/dangers with message text now have a correctly spaced two-line card and variable-height stacking. The follow-up screenshot shows the guidance.
- Source screenshots archive Git blob: `2a8c390bf5478bfcb4e9cc34ec29a850e7347038`; full client log: `18aa4ec81e636ca49427eb67d5d7853d7076ea78`; JUnit results archive: `4514587f79e95c973a8787749afeddea11f726db`.
- Production JAR: `release/BlackList-0.0.1.jar`, 29,416,299 bytes; SHA256 `2d63cc390797caf53cf56127bd1577a9f91776ef3b32828056313e2e893e0fbf`. ZIP integrity and downloaded checksum verified.
- Crowd coverage asserts quality/geometry policy activation and release, not a measured FPS gain or exhaustive occupancy coverage for every particle producer.

Initial run `49871377087` compiled and ran **107 tests: 106 passed, 1 skipped, 0 failed**. Its actual-world totem check failed. Diagnosis: modern LivingEntity clamps absorption to the MAX_ABSORPTION attribute; the dummy had the default zero ceiling. The follow-up explicitly sets a local dummy absorption ceiling before granting totem absorption; the actual-world totem check then passed. This is a real integration failure caught beyond the pure damage-rule tests, not a passing visual test.

## Manual acceptance still required

- Trigger respawn and both presets by clicking their actual buttons (the harness calls the same action methods directly).
- Check HUD editor scale/drag at minimum and maximum GUI scale, 16-character names, mobs, full HP, low HP, zero HP, and large absorption.
- Compare Light/Balanced/Cinematic in a fixed crowded scene on target hardware. Record frame caps, p95, resolution and sample size; do not quote an FPS improvement without a controlled comparison.
- Repeat failure/reload recovery on the target GPU and with third-party shaders. The controlled local exception and resource reload path passed; no live multiplayer fight was deliberately faulted.
- Independently verify real remote-player health accuracy on an authorized server. Scoreboard-derived HP is server-dependent and is not exact information on every server.
