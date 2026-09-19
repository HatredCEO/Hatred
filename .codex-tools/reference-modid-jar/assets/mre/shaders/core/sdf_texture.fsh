#version 150

#moj_import <mre:common.glsl>

in vec2 FragCoord;
in vec2 TexCoord;
in vec4 FragColor;

uniform sampler2D Sampler0;
uniform vec2 Size;
uniform vec4 Radius;
uniform float Smoothness;

out vec4 OutColor;

void main() {
    float rectAlpha = ralpha(Size, FragCoord, Radius, Smoothness);
    float distance = texture(Sampler0, TexCoord).a;
    float smoothing = max(fwidth(distance) * 0.75, 0.015);
    float iconAlpha = smoothstep(0.5 - smoothing, 0.5 + smoothing, distance);
    vec4 color = vec4(FragColor.rgb, FragColor.a * rectAlpha * iconAlpha);

    if (color.a <= 0.001) {
        discard;
    }

    OutColor = color;
}
