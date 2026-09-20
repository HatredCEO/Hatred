#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 ChaosColor;
uniform vec3 SecondaryColor;
uniform vec3 AccentColor;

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
    return mix(mix(hash(i), hash(i + vec2(1.0, 0.0)), f.x),
               mix(hash(i + vec2(0.0, 1.0)), hash(i + vec2(1.0, 1.0)), f.x), f.y);
}

float fbm(vec2 p) {
    float v = 0.0;
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += noise(p) * amp;
        p *= 2.05;
        amp *= 0.5;
    }
    return v;
}

void main() {
    vec2 uv = (texCoord - 0.5) * 2.0;
    float r = length(uv);
    if (r > 1.0) discard;

    float theta = atan(uv.y, uv.x);

    // Spreading ice front:
    float maxR = smoothstep(0.0, 0.25, Progress);
    if (r > maxR) discard;

    // Branching frost dendrites and angular ice cracks:
    float crackPattern1 = fbm(uv * 9.0 + vec2(sin(theta * 6.0) * 0.4));
    float crackPattern2 = fbm(uv * 18.0);
    float cracks = smoothstep(0.06, 0.005, abs(crackPattern1 - 0.48)) * 1.5;
    float microCracks = smoothstep(0.04, 0.005, abs(crackPattern2 - 0.50)) * 0.8;

    // Radial frost spikes
    float radialSpikes = abs(sin(theta * 8.0 + noise(uv * 4.0) * 3.0));
    float frostRing = smoothstep(0.05, 0.0, abs(r - maxR * 0.95)) * radialSpikes;

    // Frozen ice sheet core
    float iceSheet = smoothstep(maxR, 0.0, r);

    // Colors:
    vec3 colDeep = SecondaryColor * 0.8;
    vec3 colCyan = ChaosColor * 1.5;
    vec3 colWhite = AccentColor * 2.2;

    vec3 col = colDeep * iceSheet * 0.6;
    col += colCyan * ((cracks + microCracks) * 1.2 + frostRing * 1.5);
    col += colWhite * (cracks * 0.8 + frostRing * 0.9);

    float alpha = clamp((iceSheet * 0.65 + cracks * 0.8 + frostRing * 0.9) * smoothstep(1.0, 0.85, r / max(maxR, 0.01)), 0.0, 0.95);
    float lifetimeFade = smoothstep(0.0, 0.08, Progress) * smoothstep(1.0, 0.78, Progress);
    alpha *= lifetimeFade * Intensity * vertexColor.a * ColorModulator.a;

    if (alpha <= 0.01) discard;

    fragColor = vec4(col, alpha);
}
