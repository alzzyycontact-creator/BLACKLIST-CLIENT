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
