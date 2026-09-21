#version 150

uniform sampler2D Sampler0;
uniform vec2 TextureSize;
uniform float Range;
uniform float EdgeStrength;
uniform float Thickness;
uniform vec4 Color;

in vec2 texCoord;
in vec4 vertexColor;

out vec4 fragColor;

float median(float r, float g, float b) {
    return max(min(r, g), min(max(r, g), b));
}

void main() {
    vec4 texColor = texture(Sampler0, texCoord);

    float med = median(texColor.r, texColor.g, texColor.b);
    if (med <= 0.02) {
        discard;
    }

    vec2 size = TextureSize.x > 0.0 ? TextureSize : vec2(textureSize(Sampler0, 0));
    float dx = dFdx(texCoord.x) * size.x;
    float dy = dFdy(texCoord.y) * size.y;
    float toPixels = max(Range * inversesqrt(max(dx * dx + dy * dy, 0.000001)), 1.0);

    float sigDist = med - 0.5 + Thickness;
    float alpha = clamp(sigDist * toPixels + 0.5, 0.0, 1.0);

    if (alpha <= 0.004) {
        discard;
    }

    fragColor = vec4(Color.rgb, Color.a * alpha) * vertexColor;
}
