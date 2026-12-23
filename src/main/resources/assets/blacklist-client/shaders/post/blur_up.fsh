#version 330
// Dual filtering upsample: four axis taps and four diagonal taps of double weight, written at twice the
// source size. Parameters.zw is the tap offset in destination texels.
uniform sampler2D Source;
layout(std140) uniform PostParameters { vec4 Parameters; };
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec2 h=Parameters.zw*0.5;
    vec4 sum=texture(Source,texCoord+vec2(-h.x*2.0,0.0));
    sum+=texture(Source,texCoord+vec2(-h.x,h.y))*2.0;
    sum+=texture(Source,texCoord+vec2(0.0,h.y*2.0));
    sum+=texture(Source,texCoord+vec2(h.x,h.y))*2.0;
    sum+=texture(Source,texCoord+vec2(h.x*2.0,0.0));
    sum+=texture(Source,texCoord+vec2(h.x,-h.y))*2.0;
    sum+=texture(Source,texCoord+vec2(0.0,-h.y*2.0));
    sum+=texture(Source,texCoord+vec2(-h.x,-h.y))*2.0;
    fragColor=sum/12.0;
}
