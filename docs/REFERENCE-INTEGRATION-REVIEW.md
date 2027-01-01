# Clarity / Purxiy / Corz integration — source review, not a completed port

## Status

The first implementation increment is the home-button accent fix, version
`0.2.7-preview.5`, source commit `7fd48a806adc6160c6a9d03272621d449356de60`.
It does **not** contain the requested Clarity native GUI port, optional WebGUI,
new Visuals integration, Overtick port/fix, or Corz bot migration. Those remain
open. Existing Combat and bot implementations were not modified.

The user has authorized those integrations, with native Minecraft as the primary
GUI and localhost WebGUI as a separate optional interface. The previous
inspect-only Clarity scope is historical, not the current restriction.

## Latest source-of-truth correction

The user reports the 20 MB Clarity archive is incomplete. It is **not** the
complete/original integration authority. A standalone Clarity JAR has now been
acquired and decompiled for comparison; Corz retrieval still fails. See the
[current JAR and Purxiy comparison](REFERENCE-JAR-COMPARISON.md). The original
`corz-client.zip` filename is pending clarification against the Drive names.

## References actually acquired

| Archive | Bytes | Result |
|---|---:|---|
| `Clarity-1.4.8-AndroidARM64-Buildablesrc.zip` | 20,252,622 | Downloaded; source/resources read without executing its build/scripts/native libraries. |
| `Purxiy client herium.lol.zip` | 100,201,377 | Downloaded; source/resources read without executing its build/scripts/native libraries. |
| `clarity_client.zip` | 171,437,329 | Original still exceeds connector's 104,857,600-byte cap; not downloaded. |
| `CorzClient-SourcedByDexter.zip` | 46,862,263 | Download failed with connector retrieval error. Source not inspected. |
| Corz `1.21.11-2.0.3` JAR and existing Drive copy | 38,272,307 each | Both retrieval attempts failed. No decompilation or bot identity comparison performed. |

No file was copied to a public location, shared, deleted, or run. The two
successfully downloaded archives are kept in the ignored reference workspace;
none of their source/assets/native binaries have been imported into the client.
Archive and key-file SHA-256 values, Drive IDs, source paths, and module inventory
are in [REFERENCE-INTEGRATION-INVENTORY.json](REFERENCE-INTEGRATION-INVENTORY.json).

The smaller Clarity archive's README **claims** it was derived from the source
in `clarity_client.zip`, retaining custom GUI settings and modules. That claim
has not been independently compared against the inaccessible original.
It also describes Android-specific JNI and GLES substitutions. Those Android
natives must not be substituted for the desktop client's graphics libraries.

## Compatibility findings

- BlackList: Minecraft **1.21.11**, Java **21**, Yarn `1.21.11+build.6`.
- Smaller Clarity source: Minecraft **26.2**, Java **25** per its README;
  official-style Mojang names and a different rendering/GUI stack.
- Purxiy build file: Minecraft **1.21.11**, Java **21**, **official Mojang mappings**.
- Clarity GUI contains a real native `ClickGuiScreen`/`ClickGui`/`Canvas` stack,
  not just a browser. `ClickGui.java` alone is 8,428 lines. Its graphics canvas,
  config model, theme/animation state, friends, profiles and preview dependencies
  need adapters to BlackList, rather than a package-name-only copy.
- Clarity's launcher opens the browser only when its GUI mode is `Web`;
  otherwise it selects native, radial, or 3D native GUI paths. BlackList's
  primary/native entry must not be replaced by the Web launcher.

These are integration requirements, not a reason to silently substitute some
other GUI or defer an already authorized feature as if permission were missing.

## Visuals inventory and merge boundaries

The inventory lists **80 Clarity module subclasses** under `modules/visual`
(including HUD modules) and **45 Purxiy module subclasses** declaring Render,
HUD, Cosmetics, Perks or Christmas categories. The later behavior review adds
**Ripple** as a supplemental visual entry despite its `COMBAT` category, bringing
the recorded Purxiy entries to **46**. The category-only list was not an exhaustive
list of visual behavior. Helpers and classes that merely
end in `Module` are not counted as features. It also records 88 current
BlackList visual/render/HUD/cosmetic module source declarations; these are not
all guaranteed to be registered. Thirty-one source entries have an exact
normalized name match in BlackList. **A name match is only a candidate, not
proof of equivalent behavior or a completed merge.**

Review and extend existing feature owners before creating anything new:

| Reference family | Existing BlackList owner(s) to inspect | Required boundary |
|---|---|---|
| Clarity Sky Shaders; Purxiy Sky | `CustomSky`, `SkyShader` | Keep one visible sky system; do not undo prior unification. |
| Clarity Hand/Armor Shaders; Purxiy Glass | Existing Glass/material/chams paths | One settings-controlled Glass system, not separate Glass Hands/Body modules. |
| Clarity China Hat/Hats; Purxiy Halo/headwear | `ChinaHat`, `HeadwearRuntime` | Existing feature; extend styles/accessories, do not register duplicate hats. |
| Purxiy Block Outline | `BlockOverlay` | Existing feature; compare geometry and depth handling. |
| Clarity Jump Effect; Purxiy Jump Circles | `JumpFX`, `JumpEffectsRuntime` | Extend actual modes; inspect existing Clarity modes before adding. |
| Purxiy Shockwave | Terrain visual paths and `JumpFX` trigger family, not automatic equivalence | Source moves terrain visuals on land/step/blast; not just a flat jump ring. |
| Clarity Hit Particles/Kill Effect; Purxiy Ripple/Hit Splash/Afterglow | `HitFX`, `KillFX` | Ripple is a hit/kill visual effect, not a jump circle; preserve shared budgets and lifecycle. |
| Clarity Particles; Purxiy Ambience | `AmbientParticles`, `AmbientParticleField` | Compare motion/shape algorithms, not just names. |
| Clarity Player Trails; Purxiy Trail | `Trails`, weapon trail paths | Distinguish player history from weapon swing geometry. |
| Clarity Item Physics/ESP/Storage ESP/Tracers | `ItemPhysic`, `ItemESP`, `ESP`, `StorageESP`, `Tracers` | Extend settings/renderers without duplicate registrations. |
| Clarity Target Hud/Health Tags | `TargetHUD`, `Nametags`, health display paths | Do not restore the rejected opponent-health display. |
| Clarity HUD components; Purxiy HUD/Keybinds | `HudModule` and existing HUD scene/editor | Keep current persistence and module identities. |
| Clarity Player Model/Pets/Wings; Purxiy cosmetics | Existing model/pet/wing systems | Preserve original Sahur/pets; no unrelated duplicate Cillops content. |
| Clarity/Purxiy main menu | Existing `MainMenu` | Not authorization to overwrite home layout/text/startup or the historical background. |

This table identifies merge destinations only. No new visual mode is claimed
as implemented in this increment, and no full game-world visual regression run
has been performed on these references.

## Overtick: actual implementation found

Reference: `need/clarity/modules/utility/Overtick.java` (1,937 lines).
It is **not simply a game-timer multiplier**. It intercepts selected inbound
packet categories, buffers them, and replays them using configurable release
modes. The implementation includes Flow and Steady paths, timeout handling,
connection/dimension/death handling, and separately tracked/rendered ghost
entities. It also contains specialized release modes. Therefore replacing it
with the existing outgoing-movement Fake Lag module would not be equivalent.

Static-review reliability risks to reproduce before a port is accepted:

1. `enqueue` adds to an `ArrayList` without an explicit hard queue-count cap.
   A disabled/long timeout must not allow unbounded queued network state.
2. Release loops repeatedly `remove(0)`, shifting the remaining array on each
   removal. Large backlogs can make a release frame disproportionately costly.
3. Release scheduling and entry timestamps use `System.currentTimeMillis`;
   wall-clock adjustments can change elapsed-time behavior. A port needs a
   monotonic, injectable clock for deterministic timing tests.
4. Packet replay catches exceptions without reporting them. The queue may already
   have been cleared/drained, concealing incomplete state application.
5. Connection replacement can lead to disable/flush behavior that must be tested
   with stale queued packets. Old-world/connection packets must never be applied
   to a new session, dimension or disconnected handler.
6. Render ghost state, packet ownership/threading, disable/re-entry and partial
   release paths need a bounded lifecycle and explicit failure handling.

These are source observations and test targets, **not a reproduced diagnosis of
all reported failures or a completed fix**. Searches for an independent Minecraft
Overtick implementation did not yield a verified comparable source; similarly
named Screeps projects are unrelated and were not used. A marketing module list
is not evidence of algorithmic equivalence. No alternative client code has been
copied or attributed as an Overtick implementation.

## Optional localhost WebGUI: source and hardening requirements

Reference: `need/clarity/server/ClarityServer.java` and
`assets/clarity/Clarity.html` (1,120,545 bytes).

The actual Clarity server binds to `127.0.0.1:7420`. The page uses `/config`,
`/status`, friends, server-list, audio-device and preview routes. Several page
requests hardcode `http://localhost:7420`, and the original page contains a
Clarity-specific module/config model; replacing its logo alone would leave
invalid controls. BlackList module/settings serialization must be authoritative.

Before integration:

- Remain opt-in, separate from native ClickGUI, with explicit start/stop and no
  external/public deployment.
- Use BlackList branding and actual module/settings data, not the reference's
  hardcoded list. Native and web edits must share one validated config model.
- Replace hardcoded cross-origin URLs with same-origin relative requests.
- Do not copy the source's wildcard CORS defaults. Its `/config` POST lacks the
  Origin restriction present on friends POST. Apply consistent loopback Host and
  Origin validation and per-session write authorization to all mutation routes.
- Bound request bodies, concurrency and queued client-thread work. The reference
  uses `readAllBytes` and a cached thread pool; those are not suitable defaults
  for an indefinitely running configuration service without limits.
- Marshal Minecraft/config mutation to the client thread and acknowledge errors
  rather than claiming that an unsuccessful write was saved.
- Keep external fonts/CDNs optional or local, preserve GUI-only photo semantics,
  and never import Android JNI libraries into the desktop distribution.

This is limited static review of the relevant routes, not a security
certification of the entire archive.

## Corz bots: blocked, no substitutions

The original source and two JAR entries were discoverable in Drive, but all three
retrievals returned connector errors. Do not claim source identity, algorithmic
parity or functional tests. Existing Crystal/Sword/Mace/UHC/SMP bot classes are
unchanged; in particular **Crystal bot has not been mapped to UHC bot**.

An accessible copy of the **Corz bot source and its helper classes**, attached as
a smaller ZIP or supplied in an authorized GitHub repository, is needed to
continue the requested one-to-one comparison. No password, token, public sharing
or unrelated client implementation is needed.
