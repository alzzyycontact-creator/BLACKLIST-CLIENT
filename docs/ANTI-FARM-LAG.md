# Anti Farm Lag — conservative Velo-inspired adaptation

## Implemented

Minecraft target remains **1.21.11 / Yarn 1.21.11+build.6**. This is not a version
change and is not a direct import of Velo's module framework.

Find **Anti Farm Lag** beside the other client tools in **Misc** (the same GUI
routing as Performance). It is **disabled by default**, uses normal module config
persistence, and is allowed by LegitMode as a render-only module. It does not
require Performance to be enabled and does not change Performance's settings.

- **Auto** (default): samples every 20 client player ticks; two consecutive busy
  samples activate reductions. Five calm samples release them. Busy means at least
  96 item/XP *entities* within 48 blocks, or 48 observed vanilla machine sounds in
  that radius per sample. Both thresholds are configurable. This is an item/sound
  pressure detector, **not** Velo's redstone-section activity detector.
- **Always**: applies reductions after the next client player tick without waiting
  for pressure. Off restores vanilla behavior on the next render/spawn/play call.
- **Simple Item Stacks**: only the render state's repeated-model count is clamped
  to one, beyond eight blocks from the camera (distance configurable). The item
  entity, ItemStack count, pickup, physics and nearby rendering are unchanged.
- **Cosmetic particle budget**: admits up to 200 selected cosmetic requests per
  client tick. It runs at the typed ParticleManager spawn entry before allocation.
  Smoke/campfire smoke, flame, lava, splash, composter, poof, rain and snowflake are
  eligible. It does not clear existing particles and does not intercept every
  internal particle pathway. No claim of a hard cap on the entire particle engine.
  Crit, damage, totem, potion, redstone dust, block-break, portal and explosion cues
  are outside the allowlist. The budget and switch are configurable.
- **Machine sound repeat budget**: first three of each of seven vanilla
  piston/dispenser/crafter sounds per tick are kept. Sounds within eight blocks,
  looping or listener-relative sounds, other categories/namespaces and other sound
  IDs are untouched. Observed pressure is counted *before* reduction so Auto can
  stay active. Limit and switch are configurable.

The three hooks fail open when the module is off/pending, the environment pauses
it, the world is missing/changed, or the hook is called off the client thread.
World transitions, disable and mode changes reset all policy state. All three
mixin targets are explicit descriptors and use the existing fail-fast mixin
configuration instead of hiding a missing target behind `require = 0`.

## Intentionally not included

No deferred section rebuilds, no delayed light checks, no cancelled entity/world
simulation, no packet dropping, no server-side redstone changes, no forced FPS
settings or video preference rewrites. No entity removal or hard entity render
cap. No new Sodium/Vulkan dependency or optional backend mixin. Velo's more
invasive optimization paths need their own compatibility and visual correctness
work rather than blind copying.

This cannot improve a remote server's TPS. FPS gains depend on the scene and have
**not been benchmarked**. GUI/HUD/Roblox changes requested separately are not part
of this patch and are not claimed as complete here.

## Source and attribution

Reference repository: https://github.com/velo345/velo-client

Audited revision: `a314912a4ed69781392e86bfbbbd183d07278f8b`.
Reference files below `src/client/java/net/veloclient/velo/client/`:

- `modules/performance/AntiFarmLagModule.java`
- `mixin/AntiFarmLagItemMixin.java`
- `mixin/AntiFarmLagParticleMixin.java`

The budget/detector implementation is independently written for Blacklist's
module lifecycle; the single-item render-state hook follows the same small
vanilla entry-point technique. Upstream's MIT attribution/license is included
in distributable resources as `licenses/VELO-MIT.txt`.

Minecraft APIs were cross-checked against the existing source and FabricMC/yarn
`1.21.11` mappings (ParticleManager, ItemEntityRenderer, ItemStackEntityRenderState,
ItemEntityRenderState, SoundInstance). That is **not** bytecode/runtime validation.

The production tree was restored by fast-forwarding this same session branch to
its already-existing remote commit `acc62f3`. No branch switch, push, publication,
or new commit was performed. The earlier moodboard work was preserved.

## Verification performed

- Actual production `FarmRenderPolicy.java` compiled using Eclipse ECJ 3.38.0 at
  Java 21 language/target level and run on a Java 21 runtime.
- `tools/test-farm-policy.sh`: **12,242 assertions passed** covering enter/leave
  hysteresis, exact particle limits/reset across 100 ticks, independent sound
  buckets, idle/protected/toggle bypasses, observed-vs-admitted pressure, reset and
  unchanged item-copy sentinels. This is a logic harness, **not** 12,242 in-game
  tests. The same harness is called by `FarmRenderPolicyTest` in normal JUnit runs.
- Java syntax parser passed for the policy, adapters, three hooks, registration,
  LegitMode and test classes. Mixin JSON and all three registrations checked;
  client-tools routing checked; `git diff --check` passed.
- **Full Gradle/Minecraft compilation, JUnit execution through Gradle, mixin
  application, real-client compatibility and FPS measurements NOT performed.**
  This workspace has no full JDK/Gradle distribution or cached Minecraft/Fabric
  toolchain; the allowed network hosts exclude the required Maven/Mojang/Gradle
  endpoints. The attempted GitHub JDK download also failed at its asset redirect.
  A PyPI Java runtime plus an Eclipse compiler from a GitHub-hosted artifact
  allowed honest execution of the dependency-free policy only. Compiler/JRE are
  local cache/tooling, not bundled client dependencies.
- No JAR generated or delivered, and no push (the existing workflow publishes
  build artifacts on push).

## Repeat logic checks

With a full JDK 21:

```sh
JAVA_HOME=/path/to/jdk21 tools/test-farm-policy.sh
./gradlew test
```

Or a Java 21 JRE and locally supplied Eclipse compiler:

```sh
JAVA=/path/to/java ECJ_JAR=/path/to/ecj-3.38.0.jar tools/test-farm-policy.sh
```

## Required in-client checks before release

1. Launch 1.21.11, check all mixins apply, confirm module is off on a fresh config.
2. In Always, compare dropped stacks inside/outside the detail distance; verify
   visible copies change but inventory pickup quantity does not.
3. Test particle spam alongside crit/totem/potion/portal effects and existing
   Removals/HitFX. Turn the module off and confirm immediate vanilla spawning.
4. Test piston/dispenser/crafter repeats beyond eight blocks; verify nearby sounds,
   player damage, explosions, music, subtitles and SoundDetector compatibility.
5. Auto: item/XP crowd and a sound-heavy farm should activate after two samples,
   and release after five calm samples; a quiet empty field should stay idle.
6. Disable/re-enable, switch mode/dimension/server, disconnect to title, test
   authentication/LegitMode/StreamProof suspension and config reload.
7. Compare frame-time distributions in the SAME scene/camera with all other
   settings held constant, including normal Minecraft and optional Sodium.
