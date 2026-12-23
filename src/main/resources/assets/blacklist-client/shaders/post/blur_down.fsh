#version 330
// Dual filtering downsample (Bjorge, "Bandwidth-Efficient Rendering", SIGGRAPH 2015): the centre and
// four diagonal taps, written at half the source size. Parameters.zw is the tap offset in destination texels.
uniform sampler2D Source;
layout(std140) uniform PostParameters { vec4 Parameters; };
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec2 h=Parameters.zw*0.5;
    vec4 sum=texture(Source,texCoord)*4.0;
    sum+=texture(Source,texCoord-h);
    sum+=texture(Source,texCoord+h);
    sum+=texture(Source,texCoord+vec2(h.x,-h.y));
    sum+=texture(Source,texCoord-vec2(h.x,-h.y));
    fragColor=sum*0.125;
}
