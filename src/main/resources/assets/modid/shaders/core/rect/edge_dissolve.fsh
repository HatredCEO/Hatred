#version 150

#moj_import <modid:common.glsl>

in vec2 FragCoord;
in vec4 FragColor;

uniform vec2 Size;
uniform vec4 Radius;
uniform float Smoothness;
uniform float FadeWidth;
uniform vec4 ColorModulator;

out vec4 OutColor;

float hash(vec2 p) {
    p = fract(p * vec2(127.1, 311.7));
    p += dot(p, p + 19.19);
    return fract(p.x * p.y);
}

float noise(vec2 p) {
    vec2 i = floor(p);
    vec2 f = fract(p);
    f = f * f * (3.0 - 2.0 * f);
    return mix(
        mix(hash(i + vec2(0,0)), hash(i + vec2(1,0)), f.x),
        mix(hash(i + vec2(0,1)), hash(i + vec2(1,1)), f.x),
        f.y
    );
}

void main() {
    vec2 center = Size * 0.5;
    vec2 pos = FragCoord * Size;

    float dist = roundedBoxSDF(center - pos, center - 1.0, Radius);

    float bodyAlpha = 1.0 - smoothstep(1.0 - Smoothness, 1.0, dist);

    float edgeDist = dist + FadeWidth;
    float edgeMask = smoothstep(-FadeWidth, 0.0, edgeDist);

    vec2 noiseUV = pos * 0.45;
    float n = noise(noiseUV) * 0.75 + noise(noiseUV * 2.3) * 0.25;

    float threshold = edgeMask;
    float dissolved  = step(threshold, n);

    float alpha = mix(bodyAlpha, dissolved * bodyAlpha, edgeMask);

    vec4 finalColor = vec4(FragColor.rgb, FragColor.a * alpha);
    if (finalColor.a <= 0.001) discard;
    OutColor = finalColor * ColorModulator;
}
