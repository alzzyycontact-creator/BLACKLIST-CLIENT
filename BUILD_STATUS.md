# All-files-named clean-restart build — verified

Original input: `NewBlacklist.zip`, SHA-256
`cba3e6c51702ace0568d9a7e253a1cdb78a48924be2de20d0cb5df510ef447a4`.
The 1,007 original Java audit inputs remain immutable under `upstream/java`.

## Verification

- Built source commit: `216a73f7cd3998b9967d5899b44b4ea2b18934c8`.
- [Maven workflow 46754410134](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46754410134): full client compilation and source/test jobs succeeded.
- **1,009 active Java files, zero javac errors, 38 regression tests passed.**
- Actual JAR verified for all assigned top-level class entries, nested mixin
  registrations and absence of old renamed class entries.
- [Compiled artifact](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46754410134/artifacts/15542804124): 18,525,861-byte archive.
- Artifact ZIP SHA-256: `8fbfde17648b2fc096ecb1ec2c4c69d36d647671e68a8e8cb8c2fcd29abbd418`.
- JAR inside: `BlackListClient-1.21.11-2.3.1.jar`.
- [Full source artifact](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46754410134/artifacts/15543497711).

## Naming scope

All **826** remaining obfuscated active top-level Java filenames have assigned
names; **183** existing readable filenames are retained. There are **zero**
remaining short/hash obfuscated active Java filenames. The 27,177 source edits
were based on compiler-resolved type symbols, not broad token replacement.

`recovery/type-names.json` distinguishes 23 reviewed roles, 237 annotation-target
names, 341 provisional API-role labels and 225 unresolved-role maintenance names.
Assigned maintenance labels are **not recovered original proprietary names**.
Nested types, fields, methods, original audit inputs and Minecraft intermediary
names are not all semantically deobfuscated by this filename migration.

See `recovery/README.md` for reproducibility, behavior-preservation contracts,
previous-feature exclusions and service configuration exceptions.

## Runtime boundary

No real Minecraft/Aerix/GPU launch was performed. Successful compilation, class
packaging and tests do not guarantee a successful device launch. This final
report-only revision does not alter the verified active Java/resources.
