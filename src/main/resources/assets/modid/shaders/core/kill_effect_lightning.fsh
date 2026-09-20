#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 BoltColor;
uniform vec3 AccentColor;
uniform vec3 CoreColor;
uniform float BoltWidth;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

// Pseudo-random hash
float hash1(float n) {
    return fract(sin(n) * 43758.5453123);
}

void main() {
    float u = (texCoord.x - 0.5) * 2.0;
    float v = texCoord.y;

    // High frequency time steps for discrete lightning jitter
    float stepTime = floor(Time * 36.0);
    float tPhase = Time * 22.0;

    // Multi-octave fractal displacement creating the jagged lightning path
    float j1 = sin(v * 6.0 + stepTime * 1.93) * 0.16;
    float j2 = sin(v * 16.0 - stepTime * 2.71 + tPhase * 0.5) * 0.08;
    float j3 = sin(v * 38.0 + stepTime * 3.84) * 0.04;
    float j4 = sin(v * 86.0 - stepTime * 5.12) * 0.02;
    float j5 = sin(v * 170.0 + stepTime * 7.41) * 0.01;
    float displacement = j1 + j2 + j3 + j4 + j5;

    // Distance from fragment to jagged bolt trunk
    float d = abs(u - displacement);

    // Dynamic width scaling (massive bolt)
    float w = max(0.4, BoltWidth);

    // 1. Blinding Incandescent Core (pure white-hot arc)
    float core = exp(-pow(d / (0.055 * w), 2.0));

    // 2. High-energy Plasma Envelope
    float plasma = exp(-pow(d / (0.16 * w), 1.8));

    // 3. Electric Corona Glow
    float corona = exp(-pow(d / (0.42 * w), 1.4));

    // 4. Ambient Ionization Aura
    float aura = exp(-pow(d / (0.90 * w), 1.1));

    // 5. Tendril Forks (branching bolts arcing sideways)
    float bSeed = stepTime * 0.37;
    float b1Y = 0.65;
    float b1Mask = smoothstep(0.25, 0.50, v) * smoothstep(0.85, 0.65, v);
    float b1Curve = displacement + (1.0 - (v - 0.35) * 1.8) * 0.38 * sin(v * 18.0 + bSeed * 1.5);
    float branch1 = exp(-pow(abs(u - b1Curve) / (0.04 * w), 2.0)) * b1Mask;

    float b2Mask = smoothstep(0.12, 0.32, v) * smoothstep(0.60, 0.42, v);
    float b2Curve = displacement - (1.0 - (v - 0.15) * 2.2) * 0.34 * cos(v * 22.0 - bSeed * 2.1);
    float branch2 = exp(-pow(abs(u - b2Curve) / (0.035 * w), 2.0)) * b2Mask;

    float b3Mask = smoothstep(0.40, 0.58, v) * smoothstep(0.92, 0.76, v);
    float b3Curve = displacement + (1.0 - (v - 0.40) * 1.6) * 0.42 * sin(v * 26.0 + bSeed * 3.3);
    float branch3 = exp(-pow(abs(u - b3Curve) / (0.035 * w), 2.0)) * b3Mask;

    float totalBranches = (branch1 + branch2 + branch3) * 1.4;

    // Ground impact flash bloom near the base (v -> 0.0)
    float groundFlare = exp(-pow(u / (0.85 * w), 2.0)) * exp(-pow(v / 0.18, 2.0)) * 2.2;

    // Rapid lightning strobe flicker
    float flicker = 0.84 + 0.16 * sin(Time * 90.0) * cos(Time * 140.0);

    // Color compositing
    vec3 col = CoreColor * (core * 3.6 + groundFlare * 0.8);
    col += BoltColor * (plasma * 2.4 + totalBranches * 2.0 + groundFlare * 1.6);
    col += AccentColor * (corona * 1.6 + aura * 0.9);

    float alpha = clamp(
        (core * 1.6 + plasma * 1.2 + corona * 0.75 + aura * 0.35 + totalBranches + groundFlare)
        * flicker * Intensity * vertexColor.a * ColorModulator.a,
        0.0, 1.0
    );

    fragColor = vec4(col, alpha);
}
