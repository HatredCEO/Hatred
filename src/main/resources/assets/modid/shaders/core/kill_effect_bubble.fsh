#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 SoapColor;
uniform vec3 AccentColor;

in vec3 vViewPos;
in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    // 1. View vector & Analytical view-space normal from screen-space derivatives
    vec3 V = -normalize(vViewPos);
    vec3 dX = dFdx(vViewPos);
    vec3 dY = dFdy(vViewPos);
    vec3 N = normalize(cross(dX, dY));
    if (dot(N, V) < 0.0) {
        N = -N; // Dual-sided bubble rendering for internal & external reflections
    }

    float cosThetaI = clamp(dot(N, V), 0.0, 1.0);

    // 2. Snell's law: refraction inside soap solution (n_air = 1.0, n_film = 1.333)
    float eta = 1.0 / 1.333;
    float sinThetaT2 = eta * eta * (1.0 - cosThetaI * cosThetaI);
    float cosThetaT = sqrt(max(0.0, 1.0 - sinThetaT2));

    // 3. Fast Thin-Film Interference (ShaderToy ld3SDl by cornusammonis)
    // Gravitational vertical drainage gradient: thin at top (250nm), thicker at bottom (780nm)
    float yGrad = clamp(texCoord.y, 0.0, 1.0);
    float baseThickness = mix(250.0, 780.0, yGrad);

    // Dynamic fluid convection & Marangoni swirl currents on the bubble membrane
    vec2 flowUv = texCoord * vec2(4.5, 2.5) + vec2(Time * 0.10, Time * 0.05);
    float swirl1 = sin(flowUv.x * 5.0 + sin(flowUv.y * 3.5 + Time * 0.7)) * 0.5 + 0.5;
    float swirl2 = cos(flowUv.y * 5.5 - Time * 0.4 + sin(flowUv.x * 4.0)) * 0.5 + 0.5;
    float thickness = baseThickness + (swirl1 * 190.0 - swirl2 * 140.0);

    // Optical Path Difference: OPD = 2 * n * d * cos(theta_t)
    float OPD = 2.0 * 1.333 * thickness * cosThetaT;

    // Physical primary RGB wavelengths in nanometers
    vec3 wavelengths = vec3(650.0, 532.0, 445.0);

    // Phase shift with pi boundary reflection shift
    vec3 phi = 2.0 * 3.14159265 * (OPD / wavelengths) + 3.14159265;

    // Spectral cosine interference pattern
    vec3 iridescence = 0.5 + 0.5 * cos(phi);

    // 4. Fresnel reflection term (Schlick approximation for n = 1.333, R0 = 0.02)
    float fresnel = 0.02 + 0.98 * pow(1.0 - cosThetaI, 3.8);

    // Combine spectral iridescence with film tint
    vec3 filmColor = mix(iridescence, iridescence * SoapColor, 0.35);
    vec3 reflectionCol = mix(filmColor, AccentColor, 0.15) * (0.35 + 0.65 * fresnel);

    // 5. Dual crisp specular glints (distant sun & ambient sky reflections)
    vec3 L1 = normalize(vec3(0.45, 0.80, 0.38));
    vec3 H1 = normalize(L1 + V);
    float spec1 = pow(max(0.0, dot(N, H1)), 160.0);

    vec3 L2 = normalize(vec3(-0.60, 0.45, -0.55));
    vec3 H2 = normalize(L2 + V);
    float spec2 = pow(max(0.0, dot(N, H2)), 80.0) * 0.40;

    vec3 specColor = vec3(1.0) * (spec1 * 2.2 + spec2 * 1.4);

    // 6. Surface iridescent glow rim
    float rimGlow = pow(1.0 - cosThetaI, 2.0) * 0.35;
    vec3 rimCol = mix(iridescence, AccentColor, 0.30) * rimGlow;

    vec3 finalRgb = reflectionCol + specColor + rimCol;

    // 7. Soap bubble transparency & popping cutoff
    // High center transparency so suffocating victim is crystal-clear inside!
    float centerAlpha = mix(0.14, 0.92, pow(1.0 - cosThetaI, 2.8));
    float alpha = clamp(centerAlpha + (spec1 + spec2) * 0.8, 0.0, 1.0);

    // Smooth entry fade-in
    alpha *= smoothstep(0.0, 0.04, Progress);

    // Instant pop cutoff at Progress >= 0.70 (pops like real soap bubble!)
    if (Progress >= 0.70) {
        discard;
    }

    alpha *= vertexColor.a * ColorModulator.a * Intensity;
    if (alpha <= 0.005) {
        discard;
    }

    fragColor = vec4(finalRgb, alpha);
}
