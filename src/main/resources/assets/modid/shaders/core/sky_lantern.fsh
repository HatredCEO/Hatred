#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform vec3 LanternColor;
uniform float GlowIntensity;
uniform float Flicker;

in vec3 vViewPos;
in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float u = texCoord.x;
    float v = texCoord.y;

    // --- CASE 1: FLAME CORE & EMBER BILLBOARD (v < 0.0) ---
    if (v < 0.0) {
        // texCoord.x in [0, 1], texCoord.y in [-1, 0] -> center at (0.5, -0.5)
        vec2 flameUV = vec2(u - 0.5, v + 0.5) * 2.0;
        float d = length(flameUV);
        if (d > 1.0) {
            discard;
        }

        float coreFlicker = 1.0 + (sin(Time * 16.0) * 0.08 + cos(Time * 23.0) * 0.05) * Flicker;
        float shape = pow(clamp(1.0 - d, 0.0, 1.0), 1.8) * coreFlicker;

        // Blazing white-yellow core to fiery orange halo
        vec3 flameCore = vec3(1.0, 0.98, 0.88);
        vec3 flameEdge = vec3(1.0, 0.45, 0.06);
        vec3 flameCol = mix(flameEdge, flameCore, clamp(shape * 2.0 - 0.4, 0.0, 1.0));

        float alpha = shape * vertexColor.a * ColorModulator.a;
        if (alpha < 0.01) discard;

        fragColor = vec4(flameCol * GlowIntensity * 1.8, alpha);
        return;
    }

    // --- CASE 2: PAPER LANTERN BODY & BAMBOO RIM (v >= 0.0) ---

    // 1. Surface normal & view direction
    vec3 V = -normalize(vViewPos);
    vec3 dX = dFdx(vViewPos);
    vec3 dY = dFdy(vViewPos);
    vec3 N = normalize(cross(dX, dY));
    if (dot(N, V) < 0.0) {
        N = -N;
    }

    float NdotV = clamp(dot(N, V), 0.0, 1.0);
    float fresnel = pow(1.0 - NdotV, 2.5);

    // 2. Bottom Bamboo Hoop
    if (v < 0.032) {
        vec3 bambooDark = vec3(0.16, 0.08, 0.03);
        vec3 bambooHighlight = vec3(0.32, 0.18, 0.08);
        vec3 bambooCol = mix(bambooDark, bambooHighlight, NdotV * 0.7 + 0.3);
        fragColor = vec4(bambooCol, vertexColor.a * ColorModulator.a);
        return;
    }

    // 3. Authentic Washi Paper Texture (Fibers + Seams)
    float fiberNoise = sin(u * 160.0 + sin(v * 110.0) * 2.0) * 0.5
                     + cos(v * 200.0 + cos(u * 130.0) * 2.0) * 0.5;
    float paperGrain = fiberNoise * 0.045;

    // 4. Vertical Bamboo Struts (4 primary frame ribs around the lantern)
    float strutDist = abs(fract(u * 4.0) - 0.5);
    float strutShadow = smoothstep(0.06, 0.0, strutDist) * 0.28;

    // 5. Internal Candle Fire Illumination (Subsurface Scattering & Height Falloff)
    float distToFlame = abs(v - 0.18);
    float innerGlow = exp(-distToFlame * 2.2); // Warm intense core near lower third
    float upperWarmth = smoothstep(0.4, 0.95, v) * 0.28; // Soft diffused light reaching the top
    float illumination = (innerGlow * 1.25 + upperWarmth) * (1.0 - strutShadow) + paperGrain;

    // Dynamic flickering flame pulse
    float flick = 1.0 + (sin(Time * 8.5 + u * 3.0) * 0.07 + cos(Time * 15.0) * 0.04) * Flicker;
    illumination *= flick;

    // 6. Color Gradients (Fiery Core -> Translucent Warm Rice Paper -> Deep Amber Top)
    vec3 hotCore = vec3(1.0, 0.96, 0.85);
    vec3 midWarm = LanternColor;
    vec3 deepTop = mix(LanternColor, vec3(0.65, 0.18, 0.04), 0.55);

    vec3 sssLight = mix(midWarm, hotCore, clamp(innerGlow * 0.9, 0.0, 1.0));
    vec3 paperCol = mix(deepTop, sssLight, clamp(illumination, 0.0, 1.0));

    // 7. Radiant Rim Lighting (Translucent backlight diffusion on silhouette edges)
    vec3 rimGlow = LanternColor * fresnel * 0.65;

    // 8. Final Tone & Alpha
    vec3 finalCol = (paperCol + rimGlow) * GlowIntensity;
    float baseAlpha = mix(0.91, 0.98, fresnel);
    float alpha = baseAlpha * vertexColor.a * ColorModulator.a;

    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(finalCol, alpha);
}
