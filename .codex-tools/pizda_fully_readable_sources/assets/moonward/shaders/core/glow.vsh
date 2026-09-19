#version 150
in vec3 Position;
in vec4 Color;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform vec2 Origin;
uniform vec2 Size;

out vec4 vColor;
out vec2 vTexCoord;

void main() {
    vColor = Color;
    gl_Position = ProjMat * ModelViewMat * vec4(Position, 1.0);
    
    // Вычисляем текстурные координаты [0..1]
    vec2 screenPos = (ProjMat * ModelViewMat * vec4(Position, 1.0)).xy;
    vTexCoord = (Position.xy - Origin) / Size;
}
