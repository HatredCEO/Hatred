#version 150

uniform sampler2D Sampler0;
uniform sampler2D Sampler1;
uniform vec2 Resolution;
uniform vec4 GlowColor;
uniform vec4 GlowData;

in vec2 TexCoord;
out vec4 OutColor;

const int DIRECTIONS = 16;
const int RINGS = 6;
const float TAU = 6.28318530718;

float handMask(vec2 uv) {
    if (uv.x <= 0.0 || uv.y <= 0.0 || uv.x >= 1.0 || uv.y >= 1.0) {
        return 0.0;
    }
    float depthAfter = texture(Sampler0, uv).r;
    float depthBefore = texture(Sampler1, uv).r;
    return smoothstep(0.00008, 0.00038, depthBefore - depthAfter);
}

void main() {
    vec2 pixel = 1.0 / max(Resolution, vec2(1.0));
    float center = handMask(TexCoord);
    float lineRadius = max(0.75, GlowData.x);
    float glowRadius = max(lineRadius, GlowData.y);

    float nearMask = 0.0;
    float halo = 0.0;
    float haloWeight = 0.0;

    for (int ring = 1; ring <= RINGS; ring++) {
        float progress = float(ring) / float(RINGS);
        float radius = mix(lineRadius, glowRadius, progress);
        float weight = pow(1.0 - progress * 0.82, 1.65);
        for (int direction = 0; direction < DIRECTIONS; direction++) {
            float angle = float(direction) / float(DIRECTIONS) * TAU;
            vec2 offset = vec2(cos(angle), sin(angle)) * pixel * radius;
            float sampleValue = handMask(TexCoord + offset);
            halo += sampleValue * weight;
            haloWeight += weight;
        }
    }

    for (int direction = 0; direction < DIRECTIONS; direction++) {
        float angle = float(direction) / float(DIRECTIONS) * TAU;
        vec2 offset = vec2(cos(angle), sin(angle)) * pixel * lineRadius;
        nearMask = max(nearMask, handMask(TexCoord + offset));
    }

    float outside = 1.0 - smoothstep(0.02, 0.32, center);
    float line = smoothstep(0.10, 0.72, nearMask) * outside;
    float glow = smoothstep(0.015, 0.34, halo / max(haloWeight, 0.001)) * outside;
    glow *= GlowData.z;

    float alpha = clamp((line * 0.92 + glow * 0.58) * GlowData.w, 0.0, 0.94);
    if (alpha <= 0.002) {
        discard;
    }

    vec3 core = mix(GlowColor.rgb, vec3(1.0), line * 0.28);
    vec3 color = core * (0.72 + line * 0.48 + glow * 0.30);
    OutColor = vec4(color, alpha);
}
