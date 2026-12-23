#version 330

#moj_import <minecraft:dynamictransforms.glsl>

// Liquid accent goo beneath a menu label. Sampler0 holds the label's signed distance to its letters;
// the letters swell into a glossy blob around a droplet that follows the pointer, and the two merge
// through a smooth union that pulls a neck between them.
uniform sampler2D Sampler0;

in vec2 texel;
in vec4 vertexColor;
flat in vec2 dropCenter;
// x: pointer nearness, y: droplet strength, z: keyboard focus, each 0 to 1.
flat in vec3 amounts;
flat in float clock;

out vec4 fragColor;

// Texels per label unit and the encoded distance range; UiGoo writes the field with the same values.
#define UNIT 5.0
#define FIELD_MIN (-2.0 * UNIT)
#define FIELD_MAX (14.0 * UNIT)
// Goo shape in label units: how thick the letters swell beside the pointer, how far from the droplet
// they still swell, the droplet's radius, the width of the neck that joins them, the longest strand
// the droplet pulls from the letters before it lets go, and the wobble.
#define SWELL (2.8 * UNIT)
#define REACH (36.0 * UNIT)
#define DROP (4.6 * UNIT)
#define MERGE (5.0 * UNIT)
#define STRAND (20.0 * UNIT)
#define WOBBLE (0.32 * UNIT)
// Distance inside the edge where the rounded surface levels off, and the soft light just outside it.
#define DEPTH (2.2 * UNIT)
#define HALO (1.3 * UNIT)

float hash(vec2 p) {
    p = fract(p * vec2(123.34, 456.21));
    p += dot(p, p + 45.32);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p), f = fract(p);
    vec2 u = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), u.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), u.x), u.y);
}

// Distance to the letters in texels; outside the field it keeps growing with the distance to its edge.
float letters(vec2 p) {
    vec2 size = vec2(textureSize(Sampler0, 0));
    vec2 inside = clamp(p, vec2(0.5), size - 0.5);
    vec4 encoded = texture(Sampler0, inside / size);
    // Sixteen bits split over red and green; both filter linearly, so their sum does too.
    float v = encoded.r * (65280.0 / 65535.0) + encoded.g * (255.0 / 65535.0);
    return mix(FIELD_MIN, FIELD_MAX, v) + length(p - inside);
}

float smoothUnion(float a, float b, float k) {
    float h = max(k - abs(a - b), 0.0) / k;
    return min(a, b) - h * h * k * 0.25;
}

// How thickly the letters swell here: strongest beside the droplet, everywhere under keyboard focus.
// Once the pointer is on the label a thin coat spreads over all of it.
float swell(vec2 p) {
    float t = clamp(1.0 - length(p - dropCenter) / REACH, 0.0, 1.0);
    float near = amounts.x;
    return SWELL * max(amounts.z * 0.8, near * mix(0.4 * near * near, 1.0, t * t * (3.0 - 2.0 * t)));
}

// The strand from the droplet to the nearest letter: its far end and its thickness, set once per pixel.
vec2 strandEnd = vec2(0.0);
float strandWidth = 0.0;

// A goo string stretched between the droplet and the letters, thinner in its middle, and thinner
// overall the longer it is, until it lets go at STRAND.
void stretch(float radius) {
    strandWidth = 0.0;
    if (radius <= 0.0) return;
    vec2 e = vec2(1.0, 0.0);
    float reach = letters(dropCenter);
    vec2 slope = vec2(letters(dropCenter + e.xy) - letters(dropCenter - e.xy),
                      letters(dropCenter + e.yx) - letters(dropCenter - e.yx));
    strandEnd = dropCenter - slope / max(length(slope), 0.0001) * max(reach, 0.0);
    float gap = max(reach - radius, 0.0);
    strandWidth = radius * 0.42 * clamp(1.0 - gap / STRAND, 0.0, 1.0);
}

float strand(vec2 p) {
    vec2 pa = p - dropCenter, ba = strandEnd - dropCenter;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 0.0001), 0.0, 1.0);
    return length(pa - ba * h) - strandWidth * mix(1.0, 0.5, 4.0 * h * (1.0 - h));
}

// Signed distance to the goo surface in texels, negative inside.
float goo(vec2 p, float swelling) {
    float shape = letters(p) - swelling;
    float radius = DROP * amounts.y;
    if (radius > 0.0) {
        float k = MERGE * (0.35 + 0.65 * amounts.y);
        float drop = length(p - dropCenter) - radius;
        if (strandWidth > 0.0) drop = smoothUnion(drop, strand(p), k * 0.5);
        shape = smoothUnion(shape, drop, k);
    }
    vec2 q = p / UNIT;
    float wobble = noise(q * 0.45 + vec2(clock * 0.55, -clock * 0.35)) - 0.5;
    // Thin goo stays under the label's stroke instead of rippling out from it.
    return shape + wobble * 2.0 * WOBBLE * clamp(swelling / UNIT, 0.0, 1.0);
}

void main() {
    // Texels per screen pixel, so the edge stays one pixel wide at every GUI scale. Taken before any
    // discard, while the whole pixel quad is still running.
    float footprint = max(length(fwidth(texel)) * 0.7071, 0.0001);
    float swelling = swell(texel);
    float presence = clamp(swelling / UNIT, 0.0, 1.0);
    if (presence <= 0.0) discard;
    stretch(DROP * amounts.y);
    float d = goo(texel, swelling);
    if (d > HALO * 4.0) discard;
    // Central differences: on the ridges between letters the two sides cancel, so the surface reads
    // level there instead of tilting in a random direction.
    vec2 dx = vec2(1.5, 0.0), dy = vec2(0.0, 1.5);
    vec2 gradient = vec2(goo(texel + dx, swell(texel + dx)) - goo(texel - dx, swell(texel - dx)),
                         goo(texel + dy, swell(texel + dy)) - goo(texel - dy, swell(texel - dy))) / 3.0;
    vec2 outward = gradient / max(length(gradient), 1.0);
    float coverage = clamp(0.5 - d / footprint, 0.0, 1.0);

    // A rounded liquid body: steep at the rim, level once DEPTH inside, lit from the upper left.
    float depth = clamp(-d / DEPTH, 0.0, 1.0);
    float rim = 1.0 - depth;
    vec3 normal = vec3(outward * rim, sqrt(max(1.0 - rim * rim, 0.0)));
    vec3 light = normalize(vec3(-0.45, -0.7, 0.8));
    float diffuse = max(dot(normal, light), 0.0);
    float specular = pow(max(dot(normal, normalize(light + vec3(0.0, 0.0, 1.0))), 0.0), 40.0);
    float fresnel = pow(1.0 - normal.z, 2.5);
    float bounce = pow(max(dot(normal, normalize(vec3(0.55, 0.65, 0.5))), 0.0), 6.0);

    float sheen = pow(max(dot(normal, normalize(light + vec3(0.0, 0.0, 1.0))), 0.0), 8.0);

    vec3 accent = vertexColor.rgb;
    vec3 deep = accent * 0.22;
    vec3 bright = mix(accent, vec3(1.0), 0.45);
    vec3 color = mix(deep, accent, 0.25 + 0.75 * diffuse);
    // Slow marbled streaks drift through the liquid.
    vec2 q = texel / UNIT;
    float marble = noise(q * 0.22 + vec2(clock * 0.12, clock * 0.07) + noise(q * 0.5 - clock * 0.1) * 1.5);
    color = mix(color, bright, smoothstep(0.55, 0.85, marble) * 0.25 * depth);
    color = mix(color, bright, fresnel * 0.5);
    color += bright * (bounce * 0.18 + sheen * 0.14);
    color += vec3(specular * 1.1);
    // A darker skin on the very edge keeps the shape legible over light backgrounds.
    color = mix(color, deep * 0.6, (1.0 - clamp(-d / (0.3 * UNIT), 0.0, 1.0)) * 0.45);

    // Slightly clear in the middle like a gel, denser toward the rim.
    float body = coverage * mix(0.84, 0.97, fresnel);
    float halo = (1.0 - coverage) * exp(-max(d, 0.0) / HALO) * 0.22;
    float alpha = body + halo * (1.0 - body);
    vec3 rgb = (min(color, vec3(1.0)) * body + accent * halo * (1.0 - body)) / max(alpha, 0.0001);
    vec4 result = vec4(rgb, alpha * presence * vertexColor.a) * ColorModulator;
    if (result.a <= 0.002) discard;
    fragColor = result;
}
