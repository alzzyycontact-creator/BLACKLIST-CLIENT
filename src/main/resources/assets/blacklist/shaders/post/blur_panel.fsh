#version 330
// Lays the blurred scene behind one interface panel, clipped to its rounded rectangle with a one pixel
// antialiased edge. Rect is the panel in framebuffer pixels (left, bottom, right, top; origin bottom left).
// Radii are the corner radii in pixels: top right, bottom right, top left, bottom left. Shape.x is the
// panel's opacity.
uniform sampler2D Source;
layout(std140) uniform PanelParameters { vec4 Rect; vec4 Radii; vec4 Shape; };
in vec2 texCoord;
out vec4 fragColor;
void main(){
    vec2 halfSize=max((Rect.zw-Rect.xy)*0.5,vec2(0.0));
    vec2 p=gl_FragCoord.xy-(Rect.xy+Rect.zw)*0.5;
    // Rounded box distance with a radius per corner (after Inigo Quilez's sdRoundBox).
    vec2 side=p.x>0.0?Radii.xy:Radii.zw;
    float radius=clamp(p.y>0.0?side.x:side.y,0.0,min(halfSize.x,halfSize.y));
    vec2 q=abs(p)-halfSize+radius;
    float distance=length(max(q,0.0))+min(max(q.x,q.y),0.0)-radius;
    float coverage=clamp(0.5-distance,0.0,1.0)*clamp(Shape.x,0.0,1.0);
    if(coverage<=0.0)discard;
    fragColor=vec4(texture(Source,texCoord).rgb,coverage);
}
