#version 150

in vec4 vColor;
in vec2 vTexCoord;
out vec4 fragColor;

uniform vec2 Size;
uniform vec4 Radius;
uniform float GlowWidth;
uniform float GlowPower;
uniform float GlowIntensity;

float sdRoundBox(vec2 p, vec2 b, vec4 r) {
    r.xy = (p.x > 0.0) ? r.xy : r.zw;
    r.x  = (p.y > 0.0) ? r.x  : r.y;
    vec2 q = abs(p) - b + r.x;
    return min(max(q.x, q.y), 0.0) + length(max(q, 0.0)) - r.x;
}

void main() {
    vec2 pos = vTexCoord * Size;
    vec2 center = pos - Size * 0.5;
    
    float dist = sdRoundBox(center, Size * 0.5, Radius);
    
    // Мягкое многослойное свечение
    float t = 1.0 - smoothstep(-2.0, GlowWidth, dist);
    
    // Три слоя для мягкости
    float glow1 = pow(t, GlowPower * 0.5) * 0.3;
    float glow2 = pow(t, GlowPower) * 0.5;
    float glow3 = pow(t, GlowPower * 2.0) * 0.2;
    
    float glow = (glow1 + glow2 + glow3) * GlowIntensity;
    
    fragColor = vec4(vColor.rgb, glow * vColor.a);
}
