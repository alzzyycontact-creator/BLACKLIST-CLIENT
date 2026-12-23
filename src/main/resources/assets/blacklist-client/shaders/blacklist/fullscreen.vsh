#version 330
in vec3 Position;
out vec3 skyDirection;
layout(std140) uniform SkyPalette {
    vec4 BlacklistTimeResolution;
    vec4 BlacklistColorAlpha;
    vec4 BlacklistMotion;
    vec4 BlacklistCamera;
    vec4 BlacklistUnused0; vec4 BlacklistUnused1; vec4 BlacklistUnused2;
    vec4 BlacklistUnused3; vec4 BlacklistUnused4; vec4 BlacklistUnused5;
};
mat3 blacklistRotateX(float angle) {
    float c = cos(angle), s = sin(angle);
    return mat3(1.0, 0.0, 0.0, 0.0, c, s, 0.0, -s, c);
}
mat3 blacklistRotateY(float angle) {
    float c = cos(angle), s = sin(angle);
    return mat3(c, 0.0, s, 0.0, 1.0, 0.0, -s, 0.0, c);
}
void main() {
    // A single oversized triangle covers every pixel once. Native world projection cannot clip it.
    gl_Position = vec4(Position.xy, 0.0, 1.0);
    float tanV = tan(radians(BlacklistCamera.z) * 0.5);
    float aspect = BlacklistTimeResolution.y / max(1.0, BlacklistTimeResolution.z);
    vec3 ray = vec3(-Position.x * tanV * aspect, Position.y * tanV, 1.0);
    // Native camera screen-right points toward -X at yaw zero, while forward points toward +Z.
    // Core and post effects use the same unnormalized world ray; fragment stages normalize it.
    skyDirection = blacklistRotateY(BlacklistCamera.x) * blacklistRotateX(BlacklistCamera.y) * ray;
}
