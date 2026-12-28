# BlackList Client — Minecraft mod dev skills

Skills in `.claude/skills/` (13), agents in `.claude/agents/` (4).
Sources: `chouzz/minecraft-mod-dev`, `Light0mxph/mcdev-skill`, `vvs1off/fabric-skills`.

## This project

- Minecraft **1.21.x**, **Fabric**, Java 21, Gradle wrapper (`./gradlew`).
- Version in `gradle.properties` as `mod_version` (plain `x.y.z`).
- Source root `src/main/java/com/blacklist/`.
- Decompiled reference code under `com/blacklist/loader/` — obfuscated names, never rename.
- HUD: `gui/HudOverlay.java` (element registry, merge/dock), `gui/ReferenceHud.java`
  (per-element drawing), `loader/features/hud/j.java` (render pass),
  `gui/HudEditor.java` + `gui/HudEditorScreen.java` (in-game editor).
- `./gradlew build` compiles. CI's `build` job is a smoke gate, so a failed run with an
  empty annotation list still means the code compiled.

## Skill shortcut

| Task | Skill |
|---|---|
| HUD / world rendering | `fabric-client-rendering` |
| Mixins into vanilla classes | `fabric-mixins` |
| Crash or broken launch | `fabric-crash-debugging` |
| Keybinds / config screen | `fabric-config-and-keybinds` |
| Release jar | `fabric-release` |
| Minecraft version bump | `fabric-version-porting` |
