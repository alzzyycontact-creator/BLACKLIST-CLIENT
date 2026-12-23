# Public website media provenance (current revision)

Public client photos: home.webp, workspace.webp, modules.webp, cosmetics.webp.
They are actual earlier client screenshots, resized/WebP encoded, not AI images.
Source client commit: 07caab0d42379c3b106fce4535705c8bf428fb00.
Validation run: https://github.com/alzzyycontact-creator/BLACKLIST-CLIENT/actions/runs/50100433470
Screenshot archive blob: 155e147a9cfe1196efef79779b7739e9b1aa4ba5.
Mapping: home=review-home; workspace=review-eclipse-home;
modules=review-eclipse-modules; cosmetics=review-hats.
These images do not assert release availability, performance or capture privacy.

Original BL logo: assets/blacklist/textures/gui/logo-hd.png, transparent padding
cropped. Accent #9B5CFF: ModernGuiController.MODERN_VIOLET. Nebula atmosphere:
assets/blacklist/textures/sky/nebula/nebula_clouds.png.

Glass: now a procedural Three.js hands/body material study, not a photo and NOT
the original Minecraft Glass shader. Orbit/zoom/reset/roughness are interactive.
Low-FPS game scenes and their cropped details are removed from public storage.
This does not modify game performance. Original captures remain in the offline
reference-evidence archive in the full handoff ZIP for traceability.

Live sky: src/shader-sky.frag adapts the real client shader functions from
assets/blacklist-client/shaders/core/shader_sky.fsh. Source blob:
578a6bb19c404a8720be6ec828a3624696216df3. Changes: GLSL 300 ES declarations,
individual uniforms instead of UBO; user-controlled yaw/pitch/projection scale;
removal of Minecraft's depth-mask and projection reconstruction. The seven sky
functions and tone mapping remain. Default palettes come from ShaderSkies.java.
This is a browser shader viewer, not a Minecraft recording/performance test.
The shader-*.webp thumbnails are captured from that viewer, not gameplay.
No in-game-photo mode or photo fallback remains in the sky section.
