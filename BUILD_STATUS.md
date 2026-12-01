# Clean-restart build status

This source tree was restarted from the original `NewBlacklist.zip`, SHA-256
`cba3e6c51702ace0568d9a7e253a1cdb78a48924be2de20d0cb5df510ef447a4`.
It has 1,007 verified original Java inputs and 1,009 active Java sources (two
BlackList artwork geometry helpers). See `recovery/README.md` for exact scope,
evidence-based naming, exclusions, compatibility and reproduction.

The current commit's **Compile full client against Minecraft and Fabric** job is
the authoritative build result. A compiled artifact is uploaded only after full
`mvn package` succeeds. The separate source ZIP is not a runnable client.

No real Minecraft/Aerix launch or GPU test has been performed for this restart.

## Verified clean-restart result

- Source commit: `9d58da4f4abac2b2a17d95434b34bca97a50e494`.
- [Maven workflow 46748584420](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46748584420): both full-client and source ZIP jobs succeeded.
- **1,009 Java files, zero javac errors, 36 regression tests passed.**
- [Compiled JAR artifact](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46748584420/artifacts/15540562879), archive 18,472,096 bytes.
- Artifact archive SHA-256: `bdf3b842e1616f9bcaf5e991ea00dd91bc348b08a6a75bd11b8669dd6a6980fc`.
- JAR inside: `BlackListClient-1.21.11-2.3.1.jar`.
- [Full source artifact](https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/46748584420/artifacts/15540832854).

These are the new clean-restart artifacts, not the earlier 1,014-source build.
This documentation/test-fixture cleanup does not change active Java/resources.

## Follow-up: all Java file names

All 826 remaining obfuscated active top-level filenames have assigned names;
183 existing readable filenames remain. There are still 1,009 active files.
27,177 attributed edits preserve same-spelled fields/methods. Review the complete
inventory and explicit provisional-name classifications in `recovery/type-names.json`.
38 local regression tests and regenerated-asset verification pass after naming.
The named sources compiled fully in the one-off generation workflow; the current
revision's normal full Maven job plus actual-JAR class/mixin verification is the
release gate. The earlier fixed artifact above predates this naming follow-up.
