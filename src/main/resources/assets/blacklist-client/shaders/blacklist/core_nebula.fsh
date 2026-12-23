#version 330
// Adapted from a CC0 shader; original field math retained, lattice hash replaced.
in vec3 skyDirection;
layout(std140) uniform SkyPalette {
    vec4 BlacklistTimeResolution;
    vec4 BlacklistColorAlpha;
    vec4 BlacklistMotion;
    vec4 BlacklistCamera;
    vec4 BlacklistUnused0; vec4 BlacklistUnused1; vec4 BlacklistUnused2;
    vec4 BlacklistUnused3; vec4 BlacklistUnused4; vec4 BlacklistUnused5;
};
#define Direction skyDirection
#define vColor vec4(1.0)
#define Time (BlacklistTimeResolution.x * BlacklistMotion.x)
#define Accent BlacklistColorAlpha.rgb
#define ColorModulator vec4(1.0, 1.0, 1.0, BlacklistColorAlpha.a)




out vec4 OutColor;

// Integer lattice hash for star cells, exact on whole-number cells however far coordinates travel.
const uvec3 LATTICE = uvec3(0x8da6b343u, 0xd8163841u, 0xcb1ab31fu);
float hash13(vec3 p) {
    uvec3 c = uvec3(ivec3(floor(p + 0.5))) * LATTICE;
    uint h = c.x + c.y + c.z;
    h ^= h >> 16u; h *= 0x7feb352du; h ^= h >> 15u; h *= 0x846ca68bu; h ^= h >> 16u;
    return float(h >> 8u) * (1.0 / 16777216.0);
}

// Value noise lattice from blacklist_noise.png (tools/generate_sky_noise.py). G holds R shifted by
// (37, 17) texels, the step between neighboring z slices, so one bilinear fetch with smoothstep
// weights returns both slices. Cells wrap to the 256-texel period before use, so coordinates stay
// exact however far the drifting noise travels. Eight integer hashes per call cost weak GPUs most
// of their frame time.
uniform sampler2D BlacklistNoise;
float noise(vec3 p) {
    vec3 i = floor(p);
    vec3 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    vec2 cell = mod(i.xy + vec2(37.0, 17.0) * mod(i.z, 256.0), 256.0);
    vec2 slices = textureLod(BlacklistNoise, (cell + f.xy + 0.5) / 256.0, 0.0).rg;
    return mix(slices.x, slices.y, f.z);
}

float fbm3(vec3 p) {
    float v = 0.0;
    float a = 0.55;
    v += noise(p) * a;
    p = p * 2.03 + vec3(7.1, 3.2, 5.4);
    a *= 0.52;
    v += noise(p) * a;
    p = p * 2.11 + vec3(1.9, 8.3, 2.7);
    a *= 0.52;
    v += noise(p) * a;
    return v;
}

vec3 rotateY(vec3 p, float a) {
    float c = cos(a);
    float s = sin(a);
    return vec3(p.x * c - p.z * s, p.y, p.x * s + p.z * c);
}

vec3 starLayer(vec3 d, float density, float threshold, vec3 tint) {
    vec3 p = d * density;
    vec3 cell = floor(p);
    float h = hash13(cell);
    if (h < threshold) {
        return vec3(0.0);
    }

    vec3 f = fract(p) - 0.5;
    float disc = 1.0 - smoothstep(0.0, 0.045, length(f));
    float twinkle = 0.65 + 0.35 * sin(Time * 2.4 + h * 71.0);
    return mix(vec3(1.0), tint, 0.22) * disc * twinkle * ((h - threshold) / (1.0 - threshold));
}

void main() {
    vec3 d = normalize(Direction);
    vec3 accent = max(Accent, vec3(0.05));

    float vertical = abs(d.y);
    vec3 deep = accent * 0.16 + vec3(0.004, 0.003, 0.014);
    vec3 horizon = mix(deep, accent * 0.55, 0.55);
    vec3 color = mix(horizon, deep, smoothstep(0.0, 0.9, vertical));

    vec3 rd = rotateY(d, Time * 0.035);
    vec3 q = rd * 2.0 + vec3(Time * 0.035, Time * 0.018, -Time * 0.025);
    float clouds = fbm3(q);
    float filaments = fbm3(rd * 5.0 + vec3(-Time * 0.02, Time * 0.03, Time * 0.015));

    float nebula = smoothstep(0.42, 0.92, clouds) * 0.78 + smoothstep(0.55, 0.96, filaments) * 0.32;
    float band = 1.0 - abs(dot(d, normalize(vec3(0.52, 0.25, 0.82)))) * 1.35;
    band = smoothstep(0.18, 0.9, band);
    nebula += band * (0.18 + 0.45 * clouds);

    vec3 warm = mix(accent, vec3(1.0, 0.54, 0.2), 0.42);
    vec3 cool = mix(accent, vec3(0.16, 0.52, 1.0), 0.45);
    vec3 nebColor = mix(cool, warm, smoothstep(0.2, 0.95, clouds));
    vec3 core = mix(accent * 1.45, vec3(1.0, 0.95, 0.88), 0.35);
    color += nebColor * nebula * 1.2;
    color += core * pow(max(nebula - 0.52, 0.0), 1.7) * 1.25;

    float horizonGlow = pow(1.0 - smoothstep(0.0, 0.42, abs(d.y)), 1.8);
    color += mix(deep * 2.0, warm, 0.55) * horizonGlow * 0.35;

    vec3 starDir = rotateY(d, Time * 0.008);
    color += starLayer(starDir, 180.0, 0.989, mix(accent, vec3(1.0), 0.65)) * (1.0 - nebula * 0.45);
    color += starLayer(starDir, 72.0, 0.994, accent) * 1.25;

    color = color / (1.0 + color * 0.45);
    color = pow(color, vec3(0.92));

    OutColor = vec4(color, 1.0) * ColorModulator * vColor;
}
