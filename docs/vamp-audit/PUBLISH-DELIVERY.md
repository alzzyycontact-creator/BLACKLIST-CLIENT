# Clean footage, edited showcase and BlackList intro pack

## Deliverables

- [Edited showcase — 62 seconds, music/SFX, 1080p](https://drive.google.com/file/d/13HVL1-htHio3yynOgEfdq9BwqLDsvlIN/view)
- [Clean unedited recording — about 6:08, 1080p, silent](https://drive.google.com/file/d/10nbj3MiRf9vA8CYpqATQG4bn8P16ajYz/view)
- [Five BlackList intros — complete 1080p60 ZIP](https://drive.google.com/file/d/1CzIQbNKcKsGQZ8kycXx0UHVDZKyzCZ-R/view)
- [All five intros, sequential preview](https://drive.google.com/file/d/1HCUQum5ffgw2NmlfdorCGoIxFjlspSsW/view)

All links grant reader access to anyone with the link, without search discovery. Drive upload sizes and MD5 checksums match the local files.

## Real frame rate, not a misleading 60 FPS claim

The original Vamp client was rerun at native **1920×1080**, with HUD, chat and capture captions disabled. No cropping or AI removal was used to hide the old text. The renderer/effect implementation remains the owner-supplied original; only recording/control hooks and run configuration were added.

Measured ledger: **4,120 captured frames over 367.310264648 seconds = 11.2139528797 FPS** on average. Capture attempted 30 FPS with a 60 FPS client limit; software rendering/readback did not sustain that target. This improves on the previous roughly eight-frame-per-second 960×540 capture but is **not native 30/60 FPS gameplay**.

The edited timeline is 60 Hz so that titles, intro and reframing can animate at that cadence. Gameplay holds existing source frames as necessary: no optical-flow, AI interpolation, invented gameplay or benchmark claims. The standalone procedural logo intros genuinely render **300 distinct timeline frames over five seconds at 60 FPS** each.

## Clean unedited recording

- Same 35-scene sequence as the first original-client demonstration, with the same scope limits in `ORIGINAL-RUNTIME.md`.
- Silent; no logo, added title, HUD, chat, upper band, music, beat cuts or reframing.
- "Unedited" describes the content/sequence; the H.264 delivery was recompressed at original resolution to fit the upload limit. It is not lossless camera raw.
- All effects belong to **original Vamp**, not newly ported BlackList modules.
- File: `Vamp-CLEAN-1080p-RAW.mp4`, 76,653,196 bytes.
- SHA256 `a488f92a3758039ee65800536ac2f00faa57b8371f8b144dc2f9dd0c61485b1a`.
- MD5 `054a364055cf4b770cc3a066639970d6`.

## Edited showcase

- 3-second real-logo opening; 14 four-second selected shots; 3-second ending.
- Angel/Demon/Energy Wings, Shield, Trails, Footsteps, Aurora, Lanterns, Constellation, Puddles, Kill Effects Cards/Frost/Soul and closing Wings view.
- Beat-cut to a locally composed/synthesized 120 BPM electronic instrumental, with original whooshes and impacts; no third-party song was downloaded or licensed on the user's behalf.
- Short module titles, subtle reframing/grade and brief fades; source attribution says **Original Vamp Preview**, not a false claim that all modules ship in BlackList.
- 1920×1080 H.264, 60 Hz edit timeline, AAC stereo 48 kHz; source frame cadence remains as documented above.
- Final audio peak check: approximately -1.7 dBFS; full audio/video decode passes.
- File: `BlackList-Vamp-Visual-Preview-EDIT-1080p.mp4`, 34,826,062 bytes.
- SHA256 `d8b62ab7badbfd45b93e7fe74acf6bfe7d06989a587d0c85f2f7497afcd5553c`.
- MD5 `cca058b4f71486bf2ee2e4abe092730b`.

## Five intro styles

1. Sonic Collision — split actual emblem converges with expanding sonic ring.
2. Orbital Eclipse — orbital reveal, blue glow.
3. Digital Glitch — displaced RGB strips resolve into the unchanged emblem.
4. Silver Sweep — matte silver light-sweep reveal.
5. Violet Portal — purple portal/energy reveal.

Each is five seconds at 1920×1080/60 FPS. ZIP includes five sound versions, five silent MP4s, five separate synthesized SFX WAVs, previews, transparent logo PNG, manifest and usage notes. MP4 backgrounds are black, **not alpha-transparent**. Screen/Add or Luma Key can be used for compositing; original alpha PNG is also provided. Logo geometry comes from `src/main/resources/assets/blacklist-client/textures/gui/bl_logo.png`, not an invented replacement. DejaVu font license is included.

ZIP: 6,713,258 bytes, MD5 `18849cd723d42ea1c8b72a330e7c7eca`.
Sequential preview: 2,817,609 bytes, MD5 `957cc793bd725104025d24e2fe601e84`.

## Reproducibility / evidence

- Capture source commit `50be398`; original-client run **49692369741**, successful build/runtime/encode and `VAMP_SHOWCASE_PASS scenes=35`.
- Publishing export run **49694146052**, success. Complete source/export blob identifiers and capture ledger statistics are recoverable from manifest blob `56ec65ee8d7414dab10ba4e7a988c65a24d9dea5`.
- `tools/render-brand-intros.py` renders intros and original SFX using the real project logo.
- `tools/edit-vamp-showcase.py` creates the 62-second edit and original instrumental from actual captured footage.
- `tools/vamp-showcase/` and `.github/workflows/vamp-original-showcase.yml` implement isolated original-client capture.
- `.github/workflows/vamp-publish-export.yml` exports a size-bounded 1080p delivery without affecting the BlackList client.
- Generated media and dependencies remain under ignored `release/` and `.cache/`; no large media is added to the tracked source tree.
