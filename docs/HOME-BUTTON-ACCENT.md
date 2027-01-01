# Home buttons follow the live BlackList accent

Version **0.2.7-preview.5**. Verified executable source:
`7fd48a806adc6160c6a9d03272621d449356de60`.

## Fix

The selected-design path in `MainMenuButton.drawSelectedDesign` used hardcoded
purple fills and rims even though the independent B/L balloons already read
`Theme.accent`. All six buttons now derive their fill, upper/lower rim and
highlighted colors from the same live accent on every draw. No cached palette
requires reopening the menu. Mouse hover and keyboard focus share the highlighted
palette. Light/saturated accents are darkened as necessary to maintain a computed
4.5:1 foreground/background contrast ratio for the label.

No home button coordinates, navigation actions, labels, startup transition,
background, balloon behavior, Combat or bot implementation was changed.

## Verification

- Appearance CI **53136724163: success**; Windows lyrics CI **53136724151: success**.
- **102 JUnit tests: 101 passed, 1 platform-specific skip, 0 failures/errors.**
- Four new palette tests cover both button kinds, normal/highlighted state,
  green/orange hue changes, return to a previous accent without stale state,
  extreme-color label contrast and opaque rendering.
- Six Python source-cleanup tests and source-hygiene checks pass.
- **39 real Minecraft scenes** pass. Framebuffer gates inspect the interior of
  **every one of the six buttons** for both green and orange accents, not just
  the primary CTA or the balloons. All twelve button/color gates pass; over 90%
  of inset samples match their accent hue on each button. Geometry receipts are
  identical before, during and after the accent changes.
- Retained independent B/L drag, throw, return, reopen, per-letter burst and
  replacement checks pass, including both letters' green/orange tint checks.
- Historical dark background, complete startup BL mark, GUI-only PNG/JPEG photo,
  fit/stretch/reload/dimming, native Options and drawer regressions pass.
- **118.52-second, 1280×800 H.264 video**, encoded from **677 actual framebuffer
  samples** at their recorded wall-clock timing. Full video decode passes.
- Remapped JAR ZIP integrity, version and new palette class are checked locally.

See [machine-readable receipt](HOME-BUTTON-ACCENT-TEST-RECEIPT.json).

Test environment: Linux development client in Xvfb/Mesa. This is not a physical
GPU/FPS, Android, full multiplayer or every-module certification. The remapped
production JAR was inspected, not separately launched.

## Drive delivery

- [Actual button/accent regression video](https://drive.google.com/file/d/1xDyBHoXDT0dwhzwu0cfbNJsk3Cox6H6b/view).
- [JAR + exact source + video + test evidence + reference review bundle](https://drive.google.com/file/d/1GfZfSJc8NIvc5DaGb4yeq24z8sg9jLyf/view), 66,658,770 bytes.
  Uploaded size and MD5 match the local ZIP; sharing permissions were not changed.
  The final repository receipt includes the bundle hash/link; the copy inside the
  ZIP predates upload and cannot contain its own ZIP hash.

## Remaining requested work — not included in this build

Clarity native GUI, optional rebranded localhost WebGUI, new merged Visuals,
Overtick reliability improvements and exact Corz bots remain open. The successfully
acquired Clarity/Purxiy references and real compatibility findings are documented
in [the source review](REFERENCE-INTEGRATION-REVIEW.md) and its inventory. Corz
retrieval is blocked; no different bot implementation has been substituted.
