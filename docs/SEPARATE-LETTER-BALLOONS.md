# Independent B / L balloons

User clarification: two fully independent letter balloons; both follow BlackList's
current accent. No new theme picker and no ClickGUI redesign.

- Separate B/L foil and reflection textures, generated from the existing logo paths.
- Diffuse sprites are strictly grayscale. Every home render tints each body using
  live `Theme.accent`; white studio reflections, foil shading, string/knot and
  burst particles remain coherent with that accent. No violet is baked into them.
- Distinct anchors, phases, precise cropped-letter hit tests, velocities, click
  histories, held state, bursts, replacement timers and generation counts.
- The active pointer owns only one letter. Release remains routed to that letter
  even after crossing the other. Native menu widgets still get first priority.
- A burst only replaces its own letter. Both reset on resize/close/reopen. Original
  startup, historical menu backdrop and existing text/buttons are retained.
- JUnit covers letter isolation and neutral assets in addition to existing motion
  regressions. The live review exercises both letters separately and changes the
  accent to green/orange before restoring it. Pixel checks cover each body's tint
  and verify the other letter survives each burst and remains at its own anchor.

## Historical Clarity status at preview.4

**Superseded:** the user subsequently authorized native GUI, optional localhost
WebGUI, Visuals and Overtick integration. Smaller Clarity/Purxiy source archives
have now been obtained and inspected; see [current review](REFERENCE-INTEGRATION-REVIEW.md).
The following records the original archive's earlier size-limit blocker, not a
claim that no reference source is available today.

### Original archive: blocked before content access

Drive search found `clarity_client.zip`, ID `1cLMuJIyWjhe5IelcwJPbPRwsjYH1gPBc`,
**171,437,329 bytes**. The connector's raw-file download maximum is 104,857,600
bytes, so no download was attempted. Only metadata has been inspected, not source,
GUI, assets, safety or compatibility. No code was imported and nothing from the
archive was executed. User was asked for smaller parts or a smaller source/assets
archive. This limitation must not be reported as a completed Clarity review.

## Verified corrected implementation

Source `e2d5433095016a8a071b444ec66ca87a786ce02a` passed Java 21 build and
**98 JUnit tests: 97 passed, 1 Windows-only skip on Linux**. All **39 live scenes**
passed in appearance run **52947820054**; Windows lyrics run **52947819942** also
passed. Both independent bursts and green/orange accent changes were verified
in actual framebuffer pixels, not a reconstructed preview.

- B foil pixels: home 3,006 / popped 205 / replacement 3,004.
- L foil pixels: home 1,705 / popped 304 / replacement 1,689.
- Green body pixels: B 2,992 / L 1,701; orange: B 2,831 / L 1,626.
- 675 actual framebuffer samples; **118.4-second 1280×800 MP4 fully decoded**.
- Remapped JAR ZIP/version/separate assets checked; it was not independently
  launched outside the development-client test. No physical-GPU/FPS benchmark.

[Actual client video](https://drive.google.com/file/d/1beVKKeO2moY6t-2KXqRCl2nDNxFyma6B/view).
[JAR, exact source and evidence bundle](https://drive.google.com/file/d/1EOYbL8tPSamw9fF0wwoph2mCxCDE78u5/view).
Drive byte sizes/MD5 checksums match local originals; sharing was not changed.
Full receipt: `docs/SEPARATE-LETTER-TEST-RECEIPT.json`.
Previous single-BL evidence remains historical, not proof of this correction.
