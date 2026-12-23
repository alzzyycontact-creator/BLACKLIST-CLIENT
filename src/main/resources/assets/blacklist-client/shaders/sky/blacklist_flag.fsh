#version 330
layout(std140) uniform SkyPalette {
    vec4 FlagParameters; // rotation, exposure, horizon blend, reserved
};
in vec3 skyDirection;
out vec4 fragColor;

float segmentDistance(vec2 p, vec2 a, vec2 b) {
    vec2 edge = b - a;
    return length(p - a - edge * clamp(dot(p - a, edge) / dot(edge, edge), 0.0, 1.0));
}

void main() {
    vec3 d = normalize(skyDirection);
    float c = cos(FlagParameters.x), s = sin(FlagParameters.x);
    vec2 p = mat2(c, -s, s, c) * d.xz;
    float aa = max(length(fwidth(p)), 0.001);
    // A restrained BL monogram at the zenith, drawn continuously in direction space.
    float b = min(segmentDistance(p, vec2(-0.23, -0.19), vec2(-0.23, 0.19)),
        min(segmentDistance(p, vec2(-0.23, 0.19), vec2(-0.04, 0.19)),
        min(segmentDistance(p, vec2(-0.04, 0.19), vec2(-0.04, 0.02)),
        min(segmentDistance(p, vec2(-0.23, 0.02), vec2(-0.04, 0.02)),
        min(segmentDistance(p, vec2(-0.04, 0.02), vec2(-0.04, -0.19)),
            segmentDistance(p, vec2(-0.23, -0.19), vec2(-0.04, -0.19)))))));
    float l = min(segmentDistance(p, vec2(0.04, 0.19), vec2(0.04, -0.19)),
                  segmentDistance(p, vec2(0.04, -0.19), vec2(0.23, -0.19)));
    float logo = (1.0 - smoothstep(0.014 - aa, 0.014 + aa, min(b, l)))
               * smoothstep(0.78, 0.88, d.y);
    float ring = (1.0 - smoothstep(0.006 - aa, 0.006 + aa, abs(length(p) - 0.34)))
               * smoothstep(0.78, 0.88, d.y);
    vec3 dark = mix(vec3(0.055, 0.065, 0.09), vec3(0.012, 0.016, 0.028), smoothstep(0.0, 1.0, d.y));
    vec3 color = mix(dark, vec3(0.82, 0.88, 0.96), max(logo, ring * 0.6));
    if (FlagParameters.z > 0.5) color = mix(vec3(0.055, 0.065, 0.09), color, smoothstep(-0.03, 0.12, d.y));
    fragColor = vec4(clamp(color * FlagParameters.y, 0.0, 1.0), 1.0);
}
