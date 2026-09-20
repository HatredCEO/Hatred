#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform vec3 ChaosColor;
uniform vec3 SecondaryColor;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

float hash(vec2 p) {
    return fract(sin(dot(p, vec2(12.9898, 78.233))) * 43758.5453);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += noise(p) * amp;
        p *= 2.06;
        amp *= 0.5;
    }
    return v;
}

void main() {
    float mode = floor((texCoord.x + 0.5) * 0.5);
    vec2 localUV = vec2(texCoord.x - mode * 2.0, texCoord.y);
    vec2 p = localUV - vec2(0.5);
    float dist = length(p);

    if (mode >= 0.5) {
        // --- MODE 1: THANOS MICRO-ASH DUST GRAIN ---
        float angle = atan(p.y, p.x);
        float edgeNoise = fbm(vec2(cos(angle) * 3.2 + 1.5, sin(angle) * 3.2 + 1.5));
        float maxR = 0.38 + (edgeNoise - 0.5) * 0.22;
        if (dist > maxR) {
            discard;
        }

        float edgeFade = clamp((maxR - dist) / 0.08, 0.0, 1.0);
        float internalGrain = fbm(p * 11.0 + vec2(2.5, 4.0));

        // Authentic carbon/ash tones (tintable with ChaosColor and vertexColor)
        vec3 baseAsh = (length(ChaosColor) > 0.001) ? ChaosColor : vec3(0.14, 0.13, 0.13);
        vec3 secAsh = (length(SecondaryColor) > 0.001) ? SecondaryColor : vec3(0.28, 0.26, 0.25);
        vec3 charcoalCol = mix(baseAsh, secAsh, internalGrain) * vertexColor.rgb;

        float alpha = edgeFade * (0.85 + 0.15 * internalGrain) * vertexColor.a * ColorModulator.a;
        if (alpha <= 0.01) {
            discard;
        }
        fragColor = vec4(charcoalCol, alpha);
        return;
    }

    // --- MODE 0: VOLUMETRIC DUST STREAM & WISPY HAZE ---
    if (dist > 0.48) {
        discard;
    }

    // Soft Gaussian-like organic density falloff (no hard circular edge)
    float radialEdge = smoothstep(0.48, 0.05, dist);

    vec2 animCoord = p * 3.5 + vec2(sin(Time * 1.1) * 0.15, cos(Time * 0.8) * 0.15);
    float smokeNoise = fbm(animCoord);

    float density = radialEdge * (0.30 + 0.70 * smokeNoise);
    vec3 baseDust = (length(ChaosColor) > 0.001) ? ChaosColor : vec3(0.18, 0.17, 0.17);
    vec3 secDust = (length(SecondaryColor) > 0.001) ? SecondaryColor : vec3(0.32, 0.30, 0.29);
    vec3 smokeCol = mix(baseDust, secDust, smokeNoise) * vertexColor.rgb;

    float alpha = density * vertexColor.a * ColorModulator.a;
    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(smokeCol, alpha);
}
