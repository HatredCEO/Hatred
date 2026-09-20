#version 150

uniform vec4 ColorModulator;
uniform float Time;
uniform float Progress;
uniform float Intensity;
uniform vec3 BoltColor;
uniform vec3 SecondaryColor;
uniform vec3 AccentColor;
uniform float BoltWidth;

in vec3 vCamPos;
in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

mat2 rot(float a) {
    float c = cos(a);
    float s = sin(a);
    return mat2(c, -s, s, c);
}

// Shadertoy MllGRl - Thunderbolt Fractal by guil
float field(vec3 p) {
    float strength = 7.0;
    float accum = 0.0;
    float prev = 0.0;
    float tw = 0.0;
    for (int i = 0; i < 6; ++i) {
        float mag = dot(p, p);
        p = abs(p) / max(mag, 0.0001) + vec3(-0.5, -0.4, -1.45);
        float w = exp(-float(i) / 7.0);
        accum += w * exp(-strength * pow(abs(mag - prev), 2.2));
        tw += w;
        prev = mag;
    }
    return max(0.0, 5.0 * accum / tw);
}

void main() {
    vec2 uv = (texCoord - 0.5) * 2.0;

    // Ray setup centered on the billboard marker
    vec3 ro = vec3(0.0, 0.0, -2.3);
    vec3 rd = normalize(vec3(uv, 1.4));

    // Dynamic 3D rotation of the plasma sphere
    float t = Time * 2.5;
    mat2 rY = rot(t * 0.7);
    mat2 rX = rot(t * 0.4);
    ro.xz = rY * ro.xz;
    rd.xz = rY * rd.xz;
    ro.yz = rX * ro.yz;
    rd.yz = rX * rd.yz;

    // Raymarching the volumetric thunderbolt field (Shadertoy MllGRl)
    float accum = 0.0;
    float d = 0.0;
    float glow = 0.0;

    for (int i = 0; i < 30; i++) {
        vec3 p = ro + rd * d;
        float f = field(p * 0.9);
        accum += max(0.0, f - 0.25) * 0.09;
        glow += exp(-f * 2.8) * 0.045;
        d += max(0.04, 0.07 - f * 0.025);
        if (d > 3.8 || accum > 2.5) break;
    }

    // Circular mask so marker is perfectly round with smooth glow edge
    float dist = length(uv);
    float mask = smoothstep(1.0, 0.15, dist);

    // Strobe flicker
    float flicker = 0.88 + 0.12 * sin(Time * 90.0) * cos(Time * 140.0);

    // Color compositing with Themes colors
    vec3 cBolt = BoltColor * (accum * 2.0 + glow * 1.5);
    vec3 cAccent = AccentColor * (pow(accum * 0.8, 2.0) * 1.8 + glow * 0.8);
    vec3 cCore = vec3(1.0, 1.0, 1.0) * (pow(accum * 0.7, 3.2) * 2.8);

    vec3 col = (cBolt + cAccent + cCore) * flicker;
    float alpha = clamp((accum * 1.5 + glow * 0.9) * mask * Intensity * vertexColor.a * ColorModulator.a, 0.0, 1.0);

    if (alpha <= 0.01) {
        discard;
    }

    fragColor = vec4(col, alpha);
}
