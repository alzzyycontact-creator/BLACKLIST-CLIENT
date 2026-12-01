// Wet Ground and Snow Ground for Sodium 0.8 chunk terrain. SodiumTerrain resolves its BlackList
// imports, inserts this ahead of Sodium's own fragment main(), renamed blacklist_sodium_main(), and
// routes Sodium's unfogged color through blacklist_terrain(). It is never compiled on its own.
layout(std140) uniform BlackListMaterial {
    vec4 WindTime;
    vec4 Water;
    vec4 WaterFlags;
    vec4 Wet;
    vec4 Modes;
    vec4 Sun;
    vec4 Sky;
    vec4 Camera;
    vec4 Snow;
    mat4 ViewProjection;
    mat4 InverseViewProjection;
    vec4 SnowTrailInfo;
    vec4 SnowTrailBounds;
    vec4 SnowTracks[48];
    vec4 CameraWorld;
};

#moj_import <blacklist-client:snow.glsl>
#moj_import <blacklist-client:wet_ground.glsl>

in vec3 blacklist_position;
in vec3 blacklist_base;
in float blacklist_sky;
in vec3 blacklist_light;
in float blacklist_snow_cap;
in float blacklist_snow_eligible;
float blacklist_mirror = 0.0;

vec4 blacklist_terrain(vec4 color) {
    vec3 world = blacklist_position + CameraWorld.xyz;
    // Sodium's cylindrical fog distance, rebuilt here because v_FragDistance is written only with fog.
    float cylindrical = max(length(blacklist_position.xz), abs(blacklist_position.y));
    blacklist_mirror = wetSurface(color, blacklist_position, world, blacklist_sky, v_Color,
        u_FogColor.rgb, u_RenderFog, cylindrical);
    // Snow covers the wet mirror mask, as in the vanilla terrain material.
    vec3 face = normalize(cross(dFdx(blacklist_position), dFdy(blacklist_position)));
    if (dot(face, blacklist_position) > 0.0) face = -face;
    float footprint = max(length(dFdx(blacklist_position.xz)), length(dFdy(blacklist_position.xz)));
    blacklist_mirror *= 1.0 - snowSurface(color, blacklist_position, blacklist_base, world, blacklist_sky,
        blacklist_snow_cap, blacklist_snow_eligible, blacklist_light, face, footprint);
    return color;
}

void blacklist_sodium_main();

void main() {
    blacklist_sodium_main();
    if (Modes.y > .5 && blacklist_mirror > .02) fragColor.a = .25 + .2 * (1.0 - clamp(blacklist_mirror, 0.0, 1.0));
}
