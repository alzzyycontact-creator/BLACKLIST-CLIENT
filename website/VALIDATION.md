# VIP website revision — validation

## Executed successfully

- `npm run build`: TypeScript check and production Vite build.
- `npm test`: **41 passed** (32 Worker/D1/R2 integration tests; 9 i18n tests).
- `scripts/browser-review.mjs`: headless Chromium against the actual locally
  running Worker + static production build, not a mock-only frontend.
- `node --check bot/index.mjs`: syntax passes; no live gateway login attempted.
- `npm audit --omit=dev --audit-level=high`: 0 reported production vulnerabilities.

Browser assertions:

- Original BL logo path; Turkish automatic selection for `tr-TR` and English
  automatic selection for `en-US`.
- Manual language change, persistence on reload, and restoring Auto.
- Localized account-linking/setup notices in both languages.
- Client image tabs; Glass Hands/Body 3D selection; keyboard controls; VIP information modal and FAQ interaction.
- All seven real shader functions compile/link and draw nonblank, distinct WebGL
  outputs. GPU `getError()` was 0 for each. The captured pixel sums are recorded
  in `evidence/browser-results.json` in the delivery ZIP.
- No in-game-photo mode remains in the sky section.
- Mobile navigation and account dialog; no document horizontal overflow at
  320, 390, 768, or 1440px; no uncaught page JavaScript errors.
- Desktop/mobile screenshots were opened for visual review. The initial 320px
  overflow in the previous design was removed; the new purple revision passes.

## Current 3D / 360 revision

The updated browser review passes: actual mouse dragging changes Glass camera
coordinates; Hands/Body switches rebuild the procedural model; zoom, keyboard,
reset and the roughness input work. Sky mouse dragging changes yaw/pitch, yaw
can exceed one full 2π rotation, zoom changes projection, and reset restores
orientation. All seven shader functions draw nonblank distinct outputs with
zero WebGL errors. There are no gameplay-photo controls/images in the sky
section and no photos in the Glass viewer. Normal viewport and language checks
still run. Touch behavior is additionally checked with browser touch events.

The Glass chunk is lazy-loaded (~579 kB minified / ~144 kB gzip); Vite reports a
non-failing 500 kB chunk-size warning. Further optimization is optional work,
not an assertion that the warning was eliminated.

## Scope and limits

Glass now uses a procedural Three.js web material study, not the actual client
renderer. Sky is a WebGL adaptation of the client shader functions, with no
Minecraft world. Both distinctions are disclosed on the page. Low-FPS gameplay
photos are no longer public website assets; original test evidence remains in
the offline handoff reference archive. Removing a counter is not a performance
fix. The remaining menu/UI photos are authentic earlier client captures.

No new Minecraft instance was launched for this website revision. No Cloudflare
account/domain was deployed, no live Discord OAuth/gateway was tested, no real
loader JAR was published, and no payment was accepted. Backend tests mock Discord
HTTP, using real local Workers-runtime D1/R2 bindings. The Free/VIP split and
loader binaries remain unpublished. Internal `plus` is displayed as VIP.

The optional bridge has an outbox, but fail-closed gateway health and outage
reconciliation remain launch blockers for uninterrupted departure enforcement.
The Java source/modules are unchanged. See README.md and AGENT-HANDOFF.txt.
