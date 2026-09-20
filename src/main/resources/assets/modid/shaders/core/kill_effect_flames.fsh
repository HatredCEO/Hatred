#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 ChaosColor;
uniform vec3 SecondaryColor;
uniform vec3 AccentColor;
uniform float VortexSpeed;

in vec3 vCamPos;
in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

float hash(vec2 p) {
    vec3 p3 = fract(vec3(p.xyx) * vec3(0.1031, 0.1030, 0.0973));
    p3 += dot(p3, p3.yzx + 33.33);
    return fract((p3.x + p3.y) * p3.z);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    float a = hash(i);
    float b = hash(i + vec2(1.0, 0.0));
    float c = hash(i + vec2(0.0, 1.0));
    float d = hash(i + vec2(1.0, 1.0));
    return mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.55;
    for (int i = 0; i < 4; i++) {
        v += noise(p) * amp;
        p *= 2.15;
        amp *= 0.48;
    }
    return v;
}

void main() {
    float u = texCoord.x;
    float v = texCoord.y;

    // Upward convection and dynamic wave flutter
    float wave1 = sin(v * 8.0 - Time * 7.0) * 0.05 + sin(v * 16.0 + Time * 11.0) * 0.025;
    vec2 p = vec2((u + wave1) * 5.5 + Time * 0.30, v * 2.6 - Time * 4.4);

    // Multi-octave domain warping (Shadertoy classic organic flame tongues)
    vec2 warp = vec2(
        fbm(p + vec2(Time * 0.35, -Time * 0.85)),
        fbm(p + vec2(-Time * 0.25, Time * 0.65))
    );
    float n1 = fbm(p + warp * 1.70);
    float n2 = fbm(vec2((u - wave1) * 8.5 - Time * 0.45, v * 3.8 - Time * 6.0) + warp * 0.85);
    float flamePattern = n1 * 0.64 + n2 * 0.36;

    // Flame tongue profile: sharp, organic tapering towards top
    float shape = clamp(1.0 - v * 0.85, 0.0, 1.0);
    float flame = pow(clamp(flamePattern * (0.26 + 1.40 * shape), 0.0, 1.0), 1.25) * 2.3;

    // Energy tiers:
    // 1. Crisp dense flame body
    float flameBody = smoothstep(0.24, 0.66, flame);

    // 2. High-energy radiant plasma core in the center of tongues
    float plasmaCore = smoothstep(0.66, 1.15, flame);

    // 3. Volumetric Bloom & atmospheric neon halo around the flames
    float bloomHalo = pow(clamp(flame * 0.85, 0.0, 1.0), 1.30);
    float outerGlow = exp(-v * 1.5) * pow(clamp(flamePattern, 0.0, 1.0), 1.4) * 0.50;

    // Smooth ground blending: ELIMINATES hard polygon lines at base!
    float baseFade = smoothstep(0.0, 0.14, v);
    // Smooth tongue tip tapering
    float topFade = smoothstep(1.0, 0.20, v);
    float verticalFade = baseFade * topFade;

    float fireIntensity = 1.0;
    if (Progress < 0.12) {
        fireIntensity = smoothstep(0.0, 0.12, Progress);
    } else if (Progress >= 0.28 && Progress <= 0.52) {
        fireIntensity = 1.35 + 0.20 * sin(Time * 18.0);
    } else if (Progress > 0.52 && Progress <= 0.80) {
        fireIntensity = 1.45;
    } else if (Progress > 0.80) {
        fireIntensity = smoothstep(1.0, 0.80, Progress);
    }

    // Color assembly with incandescent, blazing energy:
    // Base dark velvety tone
    vec3 baseColor = SecondaryColor * 0.55;
    // Rich saturated fire body
    vec3 flameColor = mix(baseColor, ChaosColor * 1.45, flameBody);
    // Radiant Neon Bloom bleeding into the air
    vec3 bloomColor = mix(ChaosColor, AccentColor, 0.72) * (bloomHalo * 1.35 + outerGlow);
    // Blazing white-hot / incandescent plasma core
    vec3 coreColor = mix(AccentColor * 1.7, vec3(1.0, 0.96, 0.88), 0.75) * (plasmaCore * 1.50);

    vec3 col = flameColor + bloomColor + coreColor;

    float alpha = clamp(flameBody * 0.90 + bloomHalo * 0.46 + plasmaCore * 0.42 + outerGlow * 0.30, 0.0, 0.96);
    alpha *= verticalFade * fireIntensity * Intensity * vertexColor.a * ColorModulator.a;

    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(col, alpha);
}
