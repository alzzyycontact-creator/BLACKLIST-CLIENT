// Single Color Blocks for Sodium 0.9 chunk terrain. SingleColorTerrain inserts this ahead of Sodium's
// own vertex main(), renamed blacklist_sodium_main(); it is never compiled on its own.
#moj_import <blacklist-client:single_color.glsl>

out vec3 blacklist_single;

void blacklist_sodium_main();

void main() {
    blacklist_sodium_main();
    // Sodium keeps the decoded vertex in globals; its color already carries shade and occlusion.
    blacklist_single = blacklist_single_color(_vert_color.rgb) * texture(u_LightTex, _vert_tex_light_coord).rgb;
}
