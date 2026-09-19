#version 150

in vec2 FragCoord;
in vec2 TexCoord;
in vec4 FragColor;

uniform sampler2D Sampler0;
uniform vec2 Size;
uniform vec4 Radius;
uniform float Smoothness;
uniform float CornerSmoothness;
uniform float GlobalAlpha;
uniform float FresnelPower;
uniform vec3 FresnelColor;
uniform float FresnelAlpha;
uniform float BaseAlpha;
uniform bool FresnelInvert;
uniform float FresnelMix;
uniform float DistortStrength;

out vec4 OutColor;

float roundedBoxSdf(vec2 position, vec2 halfSize, vec4 radius, float cornerSmoothness) {
    radius.xy = position.x > 0.0 ? radius.xy : radius.zw;
    radius.x = position.y > 0.0 ? radius.x : radius.y;
    vec2 q = abs(position) - halfSize + radius.x;
    vec2 clamped = max(q, 0.0);
    float lengthValue = pow(
        pow(clamped.x, cornerSmoothness) + pow(clamped.y, cornerSmoothness),
        1.0 / cornerSmoothness
    );
    return min(max(q.x, q.y), 0.0) + lengthValue - radius.x;
}

void main() {
    vec2 center = Size * 0.5;
    vec2 halfSize = center - 1.0;
    vec2 position = FragCoord * Size - center;

    float distance = roundedBoxSdf(-position, halfSize, Radius, CornerSmoothness);
    float alpha = 1.0 - smoothstep(1.0 - Smoothness, 1.0, distance);
    float distanceToEdge = abs(roundedBoxSdf(position, halfSize, Radius, CornerSmoothness));
    float maxDistance = min(halfSize.x, halfSize.y);
    float edgeGradient = 1.0 - clamp(distanceToEdge / maxDistance, 0.0, 1.0);
    float base = FresnelInvert ? edgeGradient : 1.0 - edgeGradient;
    float fresnel = FresnelPower > 20.0
        ? exp(FresnelPower * log(clamp(base, 0.001, 1.0)))
        : pow(base, FresnelPower);
    fresnel = clamp(fresnel, 0.0, 1.0);

    vec2 direction = length(position) > 0.001 ? normalize(position) : vec2(0.0);
    vec2 distortedTextureCoordinate = TexCoord + direction * fresnel * DistortStrength;
    vec4 textureColor = texture(Sampler0, distortedTextureCoordinate) * FragColor;

    vec3 finalColor = mix(textureColor.rgb, FresnelColor, fresnel * FresnelMix);
    float finalAlpha = mix(BaseAlpha, FresnelAlpha, fresnel) * alpha;
    if (finalAlpha < 0.001) {
        discard;
    }

    OutColor = vec4(finalColor, finalAlpha * GlobalAlpha);
}
