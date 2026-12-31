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

## Clarity archive: read-only inspection requested, blocked before content access

Drive search found `clarity_client.zip`, ID `1cLMuJIyWjhe5IelcwJPbPRwsjYH1gPBc`,
**171,437,329 bytes**. The connector's raw-file download maximum is 104,857,600
bytes, so no download was attempted. Only metadata has been inspected, not source,
GUI, assets, safety or compatibility. No code was imported and nothing from the
archive was executed. User was asked for smaller parts or a smaller source/assets
archive. This limitation must not be reported as a completed Clarity review.

Final build/live results are pending for this revision; prior single-BL evidence
must not be used as proof of the corrected two-letter implementation.
