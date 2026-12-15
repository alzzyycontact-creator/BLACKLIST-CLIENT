# Nocturne / Wyvern / Velo integration

## 0.0.1 distribution verification update

The owner subsequently requested a JAR. The earlier no-delivery constraint is
therefore superseded. `gradle.properties` now sets `mod_version=0.0.1`.

- Fabric Loom `./gradlew build`: **PASS**, including remapJar.
- JUnit XML: **71 discovered, 70 passed, 1 skipped, 0 failures/errors**.
- Virtual-display `runClient`: **PASS** for startup intro, main-menu rendering,
  navigation, offline-session switch/restore, native menu input and bundled menu
  emote resolution/rendering. This launches the development client with real
  Fabric/Minecraft, not a simulated UI. It does not test every gameplay feature
  or prove production-JAR compatibility with arbitrary third-party modpacks.
- Final distribution ZIP CRC, entrypoints, metadata version, intermediary access
  widener, new feature classes and retired avatar-asset absence: **PASS**.
- File: `BlackList-0.0.1.jar`, **28,898,445 bytes**.
- SHA-256: `018d39c50edf6a2229976b61dc3cae73770083a5fa9296ee12c90b00096dd7b6`.
- Source commit: `76b542b3d9b6cda73fdb0a2b579fd8baecb7e581`.
- CI run: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/49454134444

The CI runner emitted nonfatal warnings for absent optional Sodium classes,
Linux narrator/flite support, offline Realms authentication and an X11 cursor
shape. Startup/menu smoke still completed. No gameplay FPS/TPS benchmark, full
world-scene test or per-style visual sign-off is claimed.

Only the current work branch was pushed. The legacy auto-publishing workflow is
skipped on this branch; the isolated packaging workflow does not push any
artifact branch or publish a release. The distribution was downloaded from
verified evidence blobs, reconstructed and SHA-256 checked locally.

The source-only verification notes below describe the previous stage; the
Gradle/JUnit/startup limitations are superseded by the results above.

## Scope and provenance

Target: Blacklist's **Minecraft 1.21.11, Yarn 1.21.11+build.6, Java 21**.
The supplied Vamp archive targets 1.21.11; the supplied Wyvern recode targets
**1.21.4**, not the host's version. They were inspected as reference material,
not added as runtime dependencies. No second client initializer, event bus,
authentication service, configuration store, shaders or bundled fonts were imported.

Both supplied clients declare `All-Rights-Reserved` in `fabric.mod.json`.
Wyvern's embedded `META-INF/LICENSE.txt` belongs to **QOS.ch (2004–2022)**;
it is not a permissive license for Wyvern itself. This integration implements
layout/effect ideas in Blacklist's own APIs instead of transplanting those
clients' implementation files or assets. A license to redistribute their original
code/assets must not be inferred from possession of their source archives.

Reference locations inspected:

- Vamp: `vamp/gui/kui/VampUiController.java`, WorldCubes and render modules.
- Wyvern: `wtf/wyvern/client/screens/menu/`, HUD Modern/Nurik/Velka families,
  JumpCircle and trail implementations.
- Velo: `velo345/velo-client`, commit
  `a314912a4ed69781392e86bfbbbd183d07278f8b`, AntiFarmLag module/mixins.
  Velo is MIT; attribution and the full license are retained in
  `src/main/resources/licenses/VELO-MIT.txt`. See [ANTI-FARM-LAG.md](ANTI-FARM-LAG.md).

## What is connected

### Menus

Select in **Settings → GUI Settings → ClickGUI Layout**:

- **Classic Menu** — unchanged default, existing single-rail interface.
- **Nocturne Menu** — Vamp-inspired four-tile cross home, Blacklist centre tile,
  category tabs, searchable module cards and the actual Blacklist inspector.
  Left click toggles/saves; right click opens settings. Escape returns home after
  focused controls/popups release it. On narrow windows the inspector is modal
  rather than squeezed into an unusable side column.
- **Panel Menu** — Wyvern-inspired draggable, collapsible category panels,
  inline settings and an Inspector action. **All categories share one responsive
  canvas; no second page or pagination.** Each column scrolls independently.
  `Reset grid` restores the packing. Previous single-row saved positions are
  ignored once through the column-layout revision change; other preferences and
  module settings are retained. Current positions continue to round-trip.

Both imported layouts have their own Modules/home, Configs, HUD editor, Settings,
close and direct layout-switch controls. Settings/Configs use the existing real
page implementations without drawing Classic's rail. The compact toolbar keeps
search and switches separate at small widths. Default packing is non-overlapping;
manually dragging panels on top of one another is still allowed.

### HUD

Select **Settings → HUD → HUD Style**, or the HUD module's Panels group:

- Blacklist (default)
- Wyvern Modern
- Wyvern Nurik
- Wyvern Velka

The style changes shared panel chrome, title/icon treatment, watermark and
coordinate/info strip. Nurik adds compact row backgrounds; Velka adds an accent
rim/gradient. Keybinds, effects, module-list cards, inventory and other widgets
using the shared panel background inherit that style. Data still comes from
Blacklist's existing live providers (player/server/FPS/time, active modules,
effects, inventory, etc.), and existing visibility, logo-side, font, docking,
placement, scaling and blur controls remain in use. The watermark's expanding
session row respects the existing editor bounds. This is **not** a claim that
every specialized Blacklist widget is an exact Wyvern replica, nor that their
entire HUD/event implementation was imported.

### Visual Fusion

**Visuals → Visual Fusion**, disabled by default, is a registered native
`WorldVisualEffect`. It joins the existing extraction/render/bloom stages,
StreamProof route, render-stage isolation, resource/world cleanup and Legit
allowlist. It does not add a separate render callback or shader pipeline.

- Vamp-inspired world-fixed 3D lattice: 6–18 block spacing, radius 1–3 cells,
  three horizontal levels, short crossfade when the snapped centre moves.
- Wyvern-inspired fading cube echoes: at most **96**, reduced by Blacklist's
  quality budget; no unbounded particle/entity list.
- Wyvern-inspired expanding double jump rings: at most **8**, 1.85 second
  lifetime. Off in the default Hybrid composition to avoid doubling JumpFX.
- Blacklist primary/secondary theme blending or custom colors, opacity,
  geometry controls, optional native bloom, Off/Low quality handling.
- Ambient / Motion / Hybrid presets set editable individual switches; presets
  are not separate modules and do not overwrite existing JumpFX/Trails settings.

Histories clear on enable/disable, world/player replacement, large teleport,
invalid coordinates or time rewind. Expiry uses Blacklist's pause-aware visual
clock. Existing Blacklist effects remain independently available. ShaderRain's
reflection/puddle GPU stack was deliberately **not** blindly copied across
renderers/versions. Existing WetGround/RealisticWater/weather features remain;
no claim is made that Vamp's complete shader suite was imported.

### Roblox removal

Removed rather than just hidden:

- Headless/Korblox module and implementation, leg renderer/factory/mesh generator.
- Roblox avatar/model mixins, accessor and renderer package.
- Roblox-specific menu body/leg preview plumbing.
- Rivals HUD module/registration.
- Valkyrie/Fedora/Void Star/Dominus families and exported horn binary/texture assets.
- Their exposed hat choices and settings; old profiles cannot reactivate them.

**Preserved:** PlayerModel's non-Roblox Cillops characters, skins, capes, wings,
cone/crown/halo/headbands and the original Blacklist Shakespeare bust/assets.
A small legacy wardrobe ABI remains so unrelated/streamed renderers still link;
retired mesh loaders return null, and the model catalog contains only Shakespeare.
No attempt is made to rewrite historical documentation or unrelated emote data.

## Verification performed

- **Clean full main-source compilation PASS**, ECJ 3.38.0 on Java 21 against
  **109 real named Minecraft/Fabric/dependency JARs**. No API stubs. This is not a
  Gradle/Loom remap build. Temporary output/dependencies are not versioned.
- `tools/test-imported-integration.sh`: **272,002 assertions PASS** against
  actual production packing/cross geometry, compact-toolbar separation and
  bounded visual history/fade/teleport/expiry/toggle behavior.
- `tools/test-farm-policy.sh`: **12,242 checks PASS**.
- `tools/test-imported-configuration.sh`: **25 assertions PASS** with actual
  compiled production classes and real dependencies: three layout round-trips,
  positions/reset migration, HUD selection, retired hats, Fusion presets,
  default-off and render-only classifications.
- `tools/verify-imported-hooks.py <named-minecraft.jar>`: all three new mixin
  descriptors match methods in the actual named target JAR; registration and
  removed avatar assets/mixins checked. **Not runtime mixin application proof.**
- `git diff --check`: PASS.

Scripts accept JDK 21, or `JAVA=/path/to/java21 ECJ_JAR=/path/to/ecj.jar`.
The configuration script additionally needs `MAIN_CLASSES` and `CLIENT_CLASSPATH`.
The policy/geometry scripts require no Minecraft downloads.

## Remaining broader game-session checks

The initial standalone checks did not launch Minecraft or package a distribution.
The 0.0.1 update above adds a normal Gradle/Loom build, JUnit and startup/menu smoke.
The remaining list is broader gameplay/visual/performance coverage, not a claim
that those scenarios have all been exercised. No JAR is committed to Git and no
release/artifact branch was auto-published.

Release checklist:

1. Normal Gradle/Loom build and Fabric 1.21.11 launch; check all mixin logs.
2. Classic → Nocturne → Panel → Classic, reopen/profile reload; search,
   category tabs, left/right actions, inline sliders, inspector popups/keybind
   capture, Configs and Settings without click-through.
3. GUI scales/viewport sizes down to 320×240; resize, drag/collapse/scroll,
   reset grid, all twelve categories and Legit mode.
4. Each HUD style, widget visibility, font/blur, watermark logo side/session
   expansion, drag/dock/scale and world/player reconnect. Verify actual live
   numbers; previews are not gameplay metrics.
5. Fusion presets, independent switches, JumpFX coexistence, quality Off/Low,
   bloom on/off, pause, teleport, world switch, StreamProof and resource reload.
6. Anti Farm Lag off/Auto/Always with item/XP farms and machine sounds; compare
   frame time using the same scene/settings. Confirm useful combat/gameplay
   particles and sounds remain. No server-TPS or zero-lag promise.
