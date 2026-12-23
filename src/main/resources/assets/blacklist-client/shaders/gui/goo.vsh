#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>

in vec3 Position;
in vec2 UV0;
in vec4 Color;
// The droplet's centre in quarter texels of the label's field.
in ivec2 UV1;
// x: droplet strength in 1/32767; y: pointer nearness in its low byte, keyboard focus in 1/127 above it.
in ivec2 UV2;

out vec2 texel;
out vec4 vertexColor;
flat out vec2 dropCenter;
flat out vec3 amounts;
flat out float clock;

void main() {
    // Position.z is the animation clock in seconds, not projected geometry depth.
    gl_Position = ProjMat * ModelViewMat * vec4(Position.xy, 0.0, 1.0);
    texel = UV0;
    vertexColor = Color;
    dropCenter = vec2(UV1) / 4.0;
    amounts = vec3(float(UV2.y & 255) / 255.0, float(UV2.x) / 32767.0, float(UV2.y >> 8) / 127.0);
    clock = Position.z;
}
