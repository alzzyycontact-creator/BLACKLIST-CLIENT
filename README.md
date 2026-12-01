# BlackList Client — clean ZIP restoration

Minecraft **1.21.11**, Fabric, Java **21**, Maven full-source build.

This implementation starts from the original `NewBlacklist.zip`, not the earlier
feature-modified client. The original 1,007 Java inputs are preserved verbatim in
`upstream/java`. Active sources are reproducible with an explicit restoration
patch, an initial semantic map and a full 1,009-file naming inventory. All 826
remaining obfuscated top-level filenames now have assigned names; provisional
API-role/unknown-role labels are clearly distinguished from reviewed roles.
See [recovery notes](recovery/README.md).

```sh
python3 tools/restore_clean_sources.py
python3 -m pip install -r tools/requirements.txt
python3 -m unittest discover -s tests -v
mvn --batch-mode --no-transfer-progress package
```

The actual mod is `target/BlackListClient-1.21.11-2.3.1.jar` **only if the full
compiler succeeds**. GitHub Actions uploads it as
`BlackListClient-1.21.11-compiled`. The sources artifact includes original audit
inputs, the explicit patch, the complete active sources and build workflow.
Source ZIP success alone never proves a working binary.

BlackList-owned logos are used in startup, menu, crosshair and requested effect
branding; original startup flow is preserved. Non-brand fonts/photos/particles
and other assets are preserved. Previous Free Character/offline UI/extra HitFX
presets are intentionally excluded from this restart. Third-party dependency
JARs are preserved; no recovered reference-client bytecode is shipped.

Read [BUILD_STATUS.md](BUILD_STATUS.md) for the current verification boundary.
Compilation is not a device launch test. Upstream automatic installer and
unowned service identities are intentionally disabled; see recovery notes.

## Latest verified named build

[Download the compiled JAR artifact](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46754410134/artifacts/15542804124).
Extract `BlackListClient-1.21.11-2.3.1.jar` from the artifact ZIP.
This named-source build passed full Maven compilation, 38 tests and an actual-JAR
check of all assigned class entries and nested mixin registrations. Game launch
remains untested. Full naming inventory: `recovery/type-names.json`.
