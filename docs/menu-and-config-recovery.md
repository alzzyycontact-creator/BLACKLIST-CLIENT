# Opening screen, Free Character and profile compatibility

## Opening screen

The intro now renders **BlackList Client** as actual typewriter glyphs using the
bundled semibold font, with a transparent BL monogram and a soft radial glow.
The supplied BLACKLIST photograph is **not** used as the intro title. Existing
wordmark/crosshair/particle assets remain available elsewhere; they were not deleted.

The old replacement had two concrete defects:

- Its atlas had eleven reveal rows and a fixed glow offset, while the renderer
  indexed frames and the glow using the longer replacement title. This sampled
  unrelated/cropped image regions. Rows, blank frame, glow position and texture
  height now agree with the full title length; texture content is regression-tested.
- It cancelled Minecraft's splash renderer. That renderer is part of the vanilla
  reload lifecycle, not just decoration. The replacement now draws at `TAIL`,
  does not cancel rendering or override grace-period checks, and never removes
  or delays the vanilla overlay. Reload completion and exception handling belong
  to Minecraft. An intro rendering error disables only the intro for the session.

The animation duration is shorter than vanilla's completion fade. Reduced motion
finishes without waiting for the animation. This does not falsely mark unfinished
resource loading as complete.

## Safe menu recovery

If custom-menu initialization or drawing throws a runtime exception, the error is
logged and the client switches to Minecraft's normal title screen for that session.
The normal title screen retains a BlackList Client button. For troubleshooting,
add this **JVM argument**, not a game argument:

```
-Dblacklist.safeMenu=true
```

Alternatively, with the game closed, set `"customMenu": false` in
`config/blacklist-client/menu.json`. Back up the file first. These switches do not
remove any modules or settings. If the launcher still fails before reaching a menu,
share `logs/latest.log` and any crash report; do not share account tokens or account
storage files. A Maven build is not an Android-launcher/GPU or in-game launch test.

## Free Character

Open **Client → Render → Free Character**, then enable the module. It is a local
menu feature and does not require joining a world. The normal profile system saves
its module state and settings.

- **Mouse Grab:** left-click and hold the main-menu character, drag it, then release
  to throw it. Physics keeps the body inside all four screen edges even while held.
  Interactions still work when passive menu motion is disabled.
- **Hide Name:** replace the username label with **Profiles**, including the button's
  accessible label. Account switching remains accessible. This only hides the name
  on the root menu, not on a server or inside an explicitly opened accounts screen.
- **Show Character:** hide/show the menu character without changing in-world players.

Releasing the mouse, leaving the menu, disabling interactions or hiding the character
clears the relevant grab state. Physics tests drag/throw toward extreme off-screen
coordinates in multiple viewport sizes and check finite, bounded positions.

## BL profile identifiers and old files

The displayed/copied/imported share-code format is now `BL-<identifier>`. Both
16-character hexadecimal IDs and decimal IDs of up to 20 digits are accepted.
For example, changing the label of an existing code to `BL-3838933938` preserves
its identifier. Previous code prefixes are accepted **only as read-only import
aliases**; the canonical output always uses `BL-`. Paths, query strings and invalid
identifiers remain rejected. A previous 21-character response-field limit was also
wrong for the longer BLACKLIST prefix; parsing now uses one bounded normalizer.

Old exported profile JSON can use its previous version-field name when
`blacklistVersion` is absent. Existing validation, preview-before-save, explicit
replacement confirmation and preservation of unfamiliar settings remain in place.
Local settings are still under `config/blacklist-client`; no old files are overwritten
or automatically deleted, and no bulk text replacement is performed on config data.

**Important:** accepting/renaming a share-code prefix does not recover its config
payload. The old remote config service is not connected to BlackList. A cloud code
still needs a compatible configured backend and an existing stored config. For now,
use the actual exported JSON file for local import; a made-up ID or a renamed old
cloud code alone cannot download unavailable data.

## Build time

GitHub Actions now caches Maven artifacts and the pinned Minecraft/Fabric/remapped
compile dependencies. It does **not** cache client classes or treat an old JAR as a
new build. Every normal `mvn package` still compiles the entire source tree. The first
cache population still takes time; later source-only builds can reuse dependency
preparation, but total runner/queue time is not guaranteed.
