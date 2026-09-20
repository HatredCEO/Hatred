#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 ChaosColor;
uniform vec3 AccentColor;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

void main() {
    float u = (texCoord.x - 0.5) * 2.0;
    float v = texCoord.y;

    // Beam plasma core and envelope
    float core = exp(-pow(u / 0.18, 2.0));
    float envelope = exp(-pow(u / 0.65, 2.0));

    // Double-helix chaotic energy tendrils
    float helixOffset = 0.36 * sin(v * 7.5 - Time * 11.0);
    float ribbon1 = exp(-pow((u - helixOffset) / 0.08, 2.0));
    float ribbon2 = exp(-pow((u + helixOffset) / 0.08, 2.0));

    // Erratic vertical lightning bolt
    float jitter = 0.06 * sin(v * 32.0 + Time * 24.0) + 0.03 * cos(v * 64.0 - Time * 30.0);
    float bolt = exp(-pow((u + jitter) / 0.035, 2.0));

    // Upward flowing plasma pulses
    float pulse = 0.5 + 0.5 * sin(v * 14.0 - Time * 16.0);

    // Height fade
    float heightFade = smoothstep(1.0, 0.65, v);
    float baseFade = smoothstep(0.0, 0.04, v);

    // Color mixing
    vec3 col = ChaosColor * (envelope * 0.75 + pulse * 0.25);
    col += AccentColor * (ribbon1 * 1.6 + ribbon2 * 1.6 + bolt * 2.2);
    col += vec3(1.0) * (core * 1.3 + bolt * 0.9);

    float alpha = clamp((envelope * 0.7 + ribbon1 * 0.9 + ribbon2 * 0.9 + bolt + core) * heightFade * baseFade * Intensity * vertexColor.a * ColorModulator.a, 0.0, 1.0);

    fragColor = vec4(col, alpha);
}
