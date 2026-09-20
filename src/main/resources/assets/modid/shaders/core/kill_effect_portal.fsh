#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 ChaosColor;
uniform vec3 SecondaryColor;
uniform vec3 AccentColor;
uniform float VortexSpeed;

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
    float amp = 0.5;
    for (int i = 0; i < 4; i++) {
        v += noise(p) * amp;
        p *= 2.08;
        amp *= 0.5;
    }
    return v;
}

float distToSegment(vec2 p, vec2 a, vec2 b) {
    vec2 pa = p - a;
    vec2 ba = b - a;
    float h = clamp(dot(pa, ba) / max(dot(ba, ba), 1e-6), 0.0, 1.0);
    return length(pa - ba * h);
}

// 12 distinct angular chaos/runic glyphs matching Valorant Prelude to Chaos
float runeDist(vec2 p, int idx) {
    float d = 999.0;
    switch (idx) {
        case 0: // 6 o'clock: bottom center
            d = min(d, distToSegment(p, vec2(-0.6, -0.2), vec2(0.6, -0.2)));
            d = min(d, distToSegment(p, vec2(-0.3, -0.2), vec2(0.2, 0.5)));
            d = min(d, distToSegment(p, vec2(0.2, 0.5), vec2(0.5, 0.1)));
            break;
        case 1: // 5 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, 0.4), vec2(0.5, -0.4)));
            d = min(d, distToSegment(p, vec2(-0.4, -0.2), vec2(0.2, 0.4)));
            break;
        case 2: // 4 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, -0.4), vec2(-0.1, 0.5)));
            d = min(d, distToSegment(p, vec2(-0.1, 0.5), vec2(0.5, -0.3)));
            d = min(d, distToSegment(p, vec2(-0.2, 0.1), vec2(0.4, 0.3)));
            break;
        case 3: // 3 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, 0.0), vec2(0.5, 0.0)));
            d = min(d, distToSegment(p, vec2(0.0, -0.5), vec2(0.0, 0.5)));
            d = min(d, distToSegment(p, vec2(-0.4, 0.3), vec2(0.0, 0.5)));
            break;
        case 4: // 2 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, -0.5), vec2(0.5, -0.5)));
            d = min(d, distToSegment(p, vec2(0.0, -0.5), vec2(0.3, 0.5)));
            d = min(d, distToSegment(p, vec2(-0.4, 0.1), vec2(0.0, -0.1)));
            break;
        case 5: // 1 o'clock
            d = min(d, distToSegment(p, vec2(-0.4, 0.5), vec2(0.2, 0.1)));
            d = min(d, distToSegment(p, vec2(0.2, 0.1), vec2(-0.3, -0.1)));
            d = min(d, distToSegment(p, vec2(-0.3, -0.1), vec2(0.4, -0.5)));
            break;
        case 6: // 12 o'clock: top center
            d = min(d, distToSegment(p, vec2(-0.6, 0.2), vec2(0.6, 0.2)));
            d = min(d, distToSegment(p, vec2(0.0, 0.2), vec2(0.0, -0.5)));
            d = min(d, distToSegment(p, vec2(-0.4, -0.1), vec2(0.0, -0.5)));
            d = min(d, distToSegment(p, vec2(0.4, -0.1), vec2(0.0, -0.5)));
            break;
        case 7: // 11 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, -0.4), vec2(0.5, 0.4)));
            d = min(d, distToSegment(p, vec2(-0.2, 0.4), vec2(0.4, -0.2)));
            break;
        case 8: // 10 o'clock
            d = min(d, distToSegment(p, vec2(-0.4, -0.5), vec2(0.4, -0.5)));
            d = min(d, distToSegment(p, vec2(-0.4, 0.5), vec2(0.4, 0.5)));
            d = min(d, distToSegment(p, vec2(-0.1, -0.5), vec2(0.2, 0.5)));
            break;
        case 9: // 9 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, 0.0), vec2(0.0, 0.5)));
            d = min(d, distToSegment(p, vec2(0.0, 0.5), vec2(0.5, 0.0)));
            d = min(d, distToSegment(p, vec2(0.0, 0.5), vec2(0.0, -0.5)));
            break;
        case 10: // 8 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, 0.3), vec2(0.5, 0.3)));
            d = min(d, distToSegment(p, vec2(-0.3, -0.4), vec2(0.3, -0.4)));
            d = min(d, distToSegment(p, vec2(0.0, 0.3), vec2(0.0, -0.4)));
            break;
        default: // 7 o'clock
            d = min(d, distToSegment(p, vec2(-0.5, -0.3), vec2(0.5, -0.3)));
            d = min(d, distToSegment(p, vec2(-0.4, 0.4), vec2(0.0, -0.3)));
            d = min(d, distToSegment(p, vec2(0.4, 0.4), vec2(0.0, -0.3)));
            break;
    }
    return d;
}

void main() {
    vec2 uv = (texCoord - 0.5) * 2.0;
    float r = length(uv);
    if (r > 1.0) {
        discard;
    }

    float theta = atan(uv.y, uv.x);

    // 1. GLOWING RUNES RING (r around 0.67)
    float runeCount = 12.0;
    float cellAngle = 6.2831853 / runeCount;
    float thetaOffset = theta + 1.5707963; // Align rune 0 at 6 o'clock
    float cellIdx = floor(thetaOffset / cellAngle);
    float cellAngleLocal = mod(thetaOffset, cellAngle) - cellAngle * 0.5;

    float rRing = 0.67;
    vec2 runeUV = vec2(cellAngleLocal * rRing / 0.068, (r - rRing) / 0.068);

    int idx = int(mod(cellIdx, 12.0));
    if (idx < 0) idx += 12;

    float d = 999.0;
    if (abs(runeUV.x) < 1.35 && abs(runeUV.y) < 1.35) {
        d = runeDist(runeUV, idx);
    }

    // Dual-layer rune emission
    float runeCore = smoothstep(0.08, 0.02, d);
    float runeBody = smoothstep(0.22, 0.04, d);
    float runeHalo = exp(-max(0.0, d) * 3.5);

    float runeRadialMask = smoothstep(0.53, 0.59, r) * smoothstep(0.83, 0.77, r);
    runeCore *= runeRadialMask;
    runeBody *= runeRadialMask;
    runeHalo *= runeRadialMask;

    // 2. DARK FORGED BASALT / SCORCHED METAL RING CHASSIS (r in [0.49, 0.86])
    float ringBase = smoothstep(0.49, 0.53, r) * smoothstep(0.87, 0.82, r);
    float stoneNoise = fbm(uv * 7.0);
    vec3 baseCharcoal = vec3(0.08, 0.06, 0.07);
    vec3 stoneCol = baseCharcoal + (stoneNoise - 0.5) * 0.025;

    // Subtle dark circular grooves (concentric trench lines)
    float innerTrench = exp(-pow((r - 0.53) / 0.012, 2.0)) * 0.4;
    float outerTrench = exp(-pow((r - 0.81) / 0.012, 2.0)) * 0.4;
    stoneCol -= (innerTrench + outerTrench) * 0.05;

    // Radial slab joints between runes
    float jointAngle = mod(thetaOffset + cellAngle * 0.5, cellAngle) - cellAngle * 0.5;
    float jointDist = abs(jointAngle) * rRing;
    float slabJoint = smoothstep(0.012, 0.002, jointDist) * ringBase * 0.25;
    stoneCol -= slabJoint * 0.04;

    // 3. SUNKEN MOLTEN MAGMA ABYSS (r < 0.52)
    float pitMask = smoothstep(0.53, 0.49, r);

    // Swirling dynamic magma vortex
    float swirlAngle = theta - Time * VortexSpeed * 1.4;
    vec2 swirlUV = vec2(cos(swirlAngle), sin(swirlAngle)) * r;
    float magmaNoise1 = fbm(swirlUV * 3.5 + vec2(Time * 0.2, -Time * 0.3));
    float magmaNoise2 = fbm(swirlUV * 6.0 + vec2(-Time * 0.4, Time * 0.25) + 1.5);
    float magmaFlow = magmaNoise1 * 0.65 + magmaNoise2 * 0.35;

    // Magma color gradient
    vec3 colPitDark = mix(SecondaryColor * 0.6, vec3(0.45, 0.02, 0.02), 0.7);
    vec3 colPitMid  = mix(ChaosColor * 1.3, vec3(0.92, 0.15, 0.03), 0.6);
    vec3 colPitHot  = mix(AccentColor * 1.6, vec3(1.0, 0.45, 0.08), 0.5);
    vec3 colPitCore = mix(AccentColor * 2.0, vec3(1.0, 0.82, 0.35), 0.6);

    vec3 pitCol = mix(colPitDark, colPitMid, magmaFlow);
    float centerGlow = smoothstep(0.48, 0.0, r);
    pitCol += colPitHot * (centerGlow * 0.65);
    pitCol += colPitCore * (centerGlow * centerGlow * 0.50);

    // Glowing fiery pit lip at the border (r ~ 0.51)
    float pitLip = exp(-pow((r - 0.51) / 0.025, 2.0)) * 0.85;
    pitCol += colPitHot * pitLip;

    // 4. FRACTURED GROUND CRACKS OUTSIDE (r in [0.80, 0.98])
    float crackN = fbm(uv * 14.0);
    float crackVal = smoothstep(0.04, 0.005, abs(crackN - 0.5));
    float outerZone = smoothstep(0.78, 0.83, r) * smoothstep(0.96, 0.86, r);
    float crackMask = crackVal * outerZone;

    // 5. COLOR COMPOSITION
    vec3 col = vec3(0.0);

    // Base stone collar + molten pit
    col += stoneCol * ringBase;
    col += pitCol * pitMask;

    // Outer rock fractures with embers
    col += vec3(0.05, 0.04, 0.04) * crackMask;
    col += colPitMid * (crackMask * 0.5);

    // Runes glowing into stone
    vec3 colRuneGlow = mix(ChaosColor, SecondaryColor, 0.3) * 1.8;
    vec3 colRuneFire = mix(ChaosColor * 1.3, AccentColor * 1.5, 0.5);
    vec3 colRuneCore = vec3(1.0, 0.96, 0.82);

    col += colRuneGlow * (runeHalo * 1.8);
    col += colRuneFire * (runeBody * 2.2);
    col += colRuneCore * (runeCore * 2.8);

    // 6. ALPHA & BLENDING
    float baseAlpha = max(pitMask, ringBase);
    float outerFade = smoothstep(0.96, 0.84, r);
    float alpha = clamp(baseAlpha + crackMask * 0.8 + runeHalo * 0.4, 0.0, 1.0) * outerFade;

    // Lifetime fade in/out
    float progressAlpha = smoothstep(0.0, 0.08, Progress) * smoothstep(1.0, 0.86, Progress);
    alpha = clamp(alpha * progressAlpha * Intensity * vertexColor.a * ColorModulator.a, 0.0, 1.0);

    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(col, alpha);
}
