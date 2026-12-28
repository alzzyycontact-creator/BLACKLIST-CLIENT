# Glass / unified Sky / home model anchor

This is a follow-up to the 22-renderer integration; the original audit JSON is a historical snapshot, not the current port status.

## Source and adaptation

`Glass`, `GlassBodyFeatureRenderer`, `BlurChain`, `ShaderPackCheck`, `ShaderSkies` and the three fragment shaders are adapted from `VampClient-source-nokey-noobf.zip` (SHA256 `cd7fc3b123776a37c6733845d58cf2c52a60faf36ebd8cd3c3ce3fce03d1cca4`). The rendering algorithms/shaders are retained; settings, module lifecycle, theme colours, projection context and rendering hooks use BlackList's APIs. This is not a rename of HandChams.

- **Glass** is one registered module. Independent **Hands** and **Body** switches, blur strength/quality, saturation, tint, detail, edge glow/width/colour and shimmer controls share the original compositor.
- Hand capture is coordinated in the existing `EchoHandMixin`, avoiding nested framebuffer captures by HandChams, EchoHand and HandOutline. Glass has priority while active; other modules' saved choices are unchanged.
- Body capture applies only to the local third-person player. Depth from the main scene occludes the body. Menu previews and other players are not replaced. Shader packs and stream-proof omitted passes do not hide the normal model.
- Resources are released on disable/world cleanup/shutdown. Failed shader compilation retains vanilla rendering.

## Single visible Sky entry

`SkyControls` now presents **Classic**, **Blacklist** and **Vamp** choices in one selector. Existing `CustomSky` and `SkyShader` persistence identities, settings and keybinds are preserved; `ShaderSkies` is a hidden backend, not an additional visible module. Vamp modes: Nebula, Lines, Aurora, Galaxy, Synthwave, Twilight, Void Rift. Style selection disables the other backends without resetting their settings. Legacy World/Shader and the new Vamp source selection all round-trip through menu preferences.

The original depth-masked fullscreen sky compositor has speed, amount, glow, wiggle, stars, Theme/Custom/Sky Default/Rainbow colours, opacity, daylight fade and Overworld-only options.

## Home model

The displayed model, hit testing and throwable simulation now use the same fitted scale and floor. The rendering path no longer independently fits an already-positioned model to a screen-footer anchor. The `Picture` model offset and the physics feet offset resolve to the same resting baseline (within pixel rounding). Fit/anchor repetition is regression-tested, including a large-prop narrow layout. This is a geometry fix; manual repeated-throw interaction on different resolutions remains useful.

## Validation

The package workflow compiles/remaps, runs unit tests and launches Minecraft with the compatibility mods. Its opt-in review exercises all seven sky shaders, first-person Glass capture and third-person Glass composition, and asserts only one visible Sky module. Runtime counters distinguish actual GPU composition from simply registering/enabling modules. Full multiplayer, shader-pack combinations and subjective visual quality still require manual testing.
