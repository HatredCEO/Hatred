#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 ChaosColor;
uniform vec3 SecondaryColor;
uniform vec3 AccentColor;

in vec3 vViewPos;
in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    // 1. Exact view-space normal from geometry derivatives
    vec3 V = -normalize(vViewPos);
    vec3 dX = dFdx(vViewPos);
    vec3 dY = dFdy(vViewPos);
    vec3 N = normalize(cross(dX, dY));
    if (dot(N, V) < 0.0) {
        N = -N;
    }

    // 2. Light vectors & glossy liquid glass specular reflections
    vec3 L1 = normalize(vec3(0.35, 0.75, 0.55));
    vec3 H1 = normalize(L1 + V);
    float spec1 = pow(max(0.0, dot(N, H1)), 64.0);

    vec3 L2 = normalize(vec3(-0.55, 0.40, -0.65));
    vec3 H2 = normalize(L2 + V);
    float spec2 = pow(max(0.0, dot(N, H2)), 32.0);

    // 3. Fresnel rim for sleek liquid glass reflections
    float NdotV = clamp(dot(N, V), 0.0, 1.0);
    float fresnel = pow(1.0 - NdotV, 3.0);

    // 4. Uniform glass body color
    vec3 glassColor = ChaosColor;

    // 5. Smooth facet diffuse lighting
    float diff1 = max(0.0, dot(N, L1));
    float diff2 = max(0.0, dot(N, L2)) * 0.35;
    float diffuse = 0.55 + 0.45 * (diff1 + diff2);

    // 6. Subtle internal liquid sheen
    float liquidWave = sin(vViewPos.y * 3.5 - Time * 2.2 + dot(vViewPos.xz, vec2(1.0, -0.7))) * 0.5 + 0.5;
    float liquidSheen = smoothstep(0.25, 0.75, liquidWave) * 0.12;

    // 7. Lekki subtelny glow kryształu (gentle luminous ice core & edge radiance)
    float glowPulse = 0.85 + 0.15 * sin(Time * 2.5 - vViewPos.y * 1.8);
    vec3 crystalGlow = mix(glassColor, AccentColor, 0.40) * (glowPulse * 0.28);
    vec3 edgeGlow = mix(glassColor, AccentColor, 0.55) * pow(fresnel, 2.5) * 0.35;

    vec3 bodyCol = glassColor * (diffuse + liquidSheen);

    // 8. Luminous liquid glass rim on edges and facet cuts
    vec3 rimCol = mix(glassColor, AccentColor, 0.40) * (fresnel * 0.40);

    // 9. Crisp specular glints (sleek crystalline reflections)
    vec3 specCol = mix(AccentColor, vec3(1.0), 0.75) * (spec1 * 0.80 + spec2 * 0.30);

    vec3 col = bodyCol * 0.90 + rimCol + specCol + crystalGlow + edgeGlow;

    // 10. Semi-transparency with enhanced crystal clarity
    float baseAlpha = mix(0.55, 0.82, fresnel);
    float exitFade = smoothstep(1.0, 0.85, Progress);
    float alpha = baseAlpha * exitFade * Intensity * vertexColor.a * ColorModulator.a;

    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(col, alpha);
}
