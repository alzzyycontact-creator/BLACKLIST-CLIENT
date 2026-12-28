# Optimization pass — 60c6cf4

## What changed

This is a targeted optimization pass, not a claim that every performance problem is solved.

1. **Grid terrain sampling:** replaces per-render-frame 50×50 column sampling and temporary height arrays with a reusable cache. Invalidates on world, block-column position, Y, radius, clock rollback, reset, or after 100 ms. Checks chunk availability before collision queries. Static geometry is unchanged; edits/loading can take up to 100 ms to appear. Animation and player interpolation still run each frame.
2. **Constellation:** the old 160-node cap only broke the innermost scan loop. The scan now exits all three loops at the quality-dependent limit. Rejects out-of-range links using squared distance before taking a square root. The bounded node count bounds pair comparisons as well. This can reduce the number of stars in previously over-limit configurations.
3. **Mist:** applies quality to shell and segment counts before generating vertices. Medium uses 28×28 instead of 40×40 (before ring count and envelope skips); Low uses 18×18. Density is approximately compensated for fewer shells, not promised pixel-identical. Ultra retains original counts. This reduces submission work and translucent overdraw rather than simply dropping vertices after computing them.
4. **Expanded visuals bridge:** no player/yaw traversal when all expanded visuals are off; reuse yaw storage for tracked players; remove departed IDs. Positive setting lookups use an identity-keyed index instead of repeated streams over settings, with misses intentionally uncached during module installation.
5. **Diagnostics:** expanded render stages now participate in the existing optional CPU profiler. Sampling tools distinguish frame intervals from GPU time and targeted terrain CPU work.

## Tests and evidence

Code revision: `60c6cf4d680a0dd367e1591cee94f7e637ff7c6d`.

- Quality/optimization run [49966689475](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49966689475): **success**.
- Java 21 build/remap, distribution integrity and **115 JUnit tests: 114 passed, 1 skipped, 0 failures/errors**. Eight new tests cover grid reuse, geometry equality, edits, invalidation, NaNs, bounds and the constellation whole-scan cap source invariant.
- Local-world Fake Player totem/death/automatic/manual respawn, profile ceilings, 12 synthetic-player crowd activation/release, one-time render quarantine and actual resource-reload recovery: passed again.
- Full GUI/render regression [49966689469](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49966689469): **success**. All 22 expanded renderers invoked; this alone does not test every event effect trigger. Glass composed hands in 64 frames and third-person body in 55 frames; all 7 sky shaders compiled/rendered. This is automated invocation/validation, not subjective visual approval of every feature.
- Individual Light and Balanced fixed-scene screenshots were retrieved and visually inspected; terrain grid and fog remained visible, with no obviously broken panel/geometry in those views.
- Separate [24-effect actual-death KillFX regression 49966689501](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49966689501): **success**. Results JSON confirms 24 PASS entries; this establishes event triggering/render submission, not subjective inspection of every effect. Results blob: `1833c1b15feafcc4446400f0a17685f54997c67c`.

### Targeted terrain replay (real world data, simulated frame timestamps)

Same fixed 50×50 area in the same Minecraft world. 120 simulated 60 Hz timestamps. Direct path warmed for 20 iterations before measurement. The cached path includes its initial build; both outputs checked for identical finite/NaN vertex heights. The measured interval excludes the final equality-check query.

| Work | Direct / cache bypass | Cached |
|---|---:|---:|
| CPU time for the replay | 54.14476 ms | 5.81589 ms |
| Column queries in measured loop | 300,000 | 50,000 |
| Rebuilds in measured loop | 120 | 20 |

The raw replay report includes one extra final equality-check rebuild, hence **52,500 queries / 21 rebuilds** for its cached total. Measured-loop queries drop by 83.3%; including that extra check the drop is 82.5%. CPU elapsed is about 89.3% lower **for this terrain sampler replay only**. This is not a frame-time or general FPS speedup; a moving player, actual edits, different frame rates and loaded terrain change reuse.

### Real rendered-frame scene observations

Linux llvmpipe software OpenGL, 1568×884, fixed camera, same world, no movement, 3-second warmup + approximately 6-second sampling per scene. Continuous screenshot capture is disabled during each measurement window; one screenshot is requested afterwards. The frame ring contains at most 240 samples. The three visual effects are Grid radius 24, Constellation radius 40 / Amount 20, and Mist. Baseline has those effects disabled; the three profiles enable them. Other earlier test modules/dummy state are retained.

| Scene | FPS from interval mean | Mean interval | p95 | Frames |
|---|---:|---:|---:|---:|
| Baseline (three effects off) | 12 | 86.82 ms | 108.15 ms | 69 |
| Light (three effects on) | 4 | 223.79 ms | 283.55 ms | 26 |
| Balanced (three effects on) | 4 | 278.24 ms | 304.08 ms | 21 |
| Cinematic (three effects on) | 3 | 295.29 ms | 343.64 ms | 20 |

**Honest interpretation:** these effects together remain expensive on the software renderer. Light costs less here, but the client is not certified smooth on user hardware. This is a single sequential observation, not randomized old-build/new-build A/B, not a GPU timer, not a universal FPS promise. Ordinary capture-heavy review FPS is not used as performance evidence.

## Reproducibility / remaining work

- `./gradlew build` with Java 21; opt-in quality workflow runs the actual-world replay/scenes.
- Need target-PC CPU/GPU, RAM, resolution, render distance, shader/mod list and a repeatable bad scene to diagnose the user's actual bottleneck.
- Still unverified: long-session memory trend, remote multiplayer behavior, target Windows/GPU driver combinations, third-party shader correctness, maximum GUI-scale combinations, controlled sustained crowded-farm comparison, stable randomized old/new FPS A/B.
- This pass does not modify server simulation, world lighting or server TPS. Does not add duplicate Glass/Sky/hat/block-overlay modules.
- Do not announce all features tested or optimization finished on the strength of a successful build.

## Files

- JAR: `BlackList-0.0.1-optimized-60c6cf4.jar`, 29,424,536 bytes.
- SHA256: `73f54dd363de899c0c3421d63b0391c81e54bb1963c74ce0a2506ddc0a9fd3f8` (download and ZIP integrity verified).
- Quality client log blob: `db65b9827938e5322f78bc009abfbb19990c76e5`.
- JUnit results archive blob: `14e9226efac9df153819faccc78dc4a1896ae423`.
- Screenshot archive blob: `9e0809eae76ec3cdefcbf32dc6c2d5344a8f4ad1`.
- Terrain replay blob: `41885630fd5187746d04f23332b3e250920365b3`.
- Fixed-scene observations blob: `36690ac9cc71c070ad4f7d953ff51037504fc0e7`.
- Generated binaries, logs and screenshots live under ignored `release/optimization/`, not in source control.
