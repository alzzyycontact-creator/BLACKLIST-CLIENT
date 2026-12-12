# Skill index — BlackList Client

33 skills in `.claude/skills/`, 9 agents in `.claude/agents/`.

## Sources

| Repo | Stars | What it adds |
|---|---|---|
| `vvs1off/fabric-skills` | 5 | 10 Fabric-specific skills + `mixin-reviewer` |
| `chouzz/minecraft-mod-dev` | 29 | Loader differences, JEI/AE2/Create interop |
| `Light0mxph/mcdev-skill` | 1 | Java + Gradle, plugins/proxies/mods |
| `Jahrome907/minecraft-agent-skills` | 231 | Modding, multiloader, CI/release, testing, worldgen |
| `A2M33/mixinsmith` | — | Real API lookup from Gradle jars, build loop, porting |

## Highest value for this repo

**`mc-source-lookup`** — before touching `net.minecraft.*`, look the member up in the
project's own named jar instead of guessing. Our compile failures have repeatedly come
from remembered signatures (`findingNotify` arity, `getEnchantmentEntries`, `hash(double,double)`).
The script is `.claude/skills/mc-source-lookup/scripts/mcsrc.py`.

> Requires a populated Gradle cache. The Arena sandbox has **no `javac`** (only a JRE), so
> `./gradlew` cannot run here and the jar is never downloaded. Run the lookup on a machine
> that has built the project once, or rely on CI's compiler output instead.

**`mc-mixins` / `fabric-mixins`** — for the vanilla hooks the HUD and ESP still need.
**`fabric-client-rendering`** — HUD element drawing, which is the current workstream.
**`mc-build-loop`** — compile/server loop semantics (same cache caveat).
**`fabric-release`** — cutting the jar once the batch is done.

## Sandbox reality

- No JDK, only `jdk4py`'s JRE 21 at `/tmp/jdkx/jdk4py/java-runtime` (not persisted).
- `./gradlew` fails with `JAVA_HOME` unset; even with it set the wrapper needs `jdk.compiler`.
- So: **verify by pushing and reading the `build` check annotations**, not by local compile.
- A `build` run that fails with an empty annotation list still means the code compiled.
