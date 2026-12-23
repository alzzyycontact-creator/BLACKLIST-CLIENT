// Single Color Blocks for Sodium 0.9 chunk terrain. SingleColorTerrain inserts this ahead of Sodium's
// own fragment main(), renamed blacklist_sodium_main(), and routes Sodium's unfogged color through
// blacklist_single_block(). Sodium's alpha cutout has already run on the textured color.
in vec3 blacklist_single;

vec4 blacklist_single_block(vec4 color) {
    return vec4(blacklist_single, color.a);
}

void blacklist_sodium_main();

void main() {
    blacklist_sodium_main();
}
