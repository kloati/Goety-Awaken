#version 150

#moj_import <fog.glsl>

in vec3 Position;
in vec4 Color;
in vec2 UV0;

uniform mat4 ModelViewMat;
uniform mat4 ProjMat;
uniform mat4 TextureMat;
uniform int FogShape;
uniform float Time;

out float vertexDistance;
out vec4 vertexColor;
out vec2 texCoord0;
out vec2 rawCoord0;

void main() {
    vec3 pos = Position;
    float f = Time * 2.0 / 24000.0;
    pos.x += sin(pos.y * 5.0 + f) * 0.02;
    pos.z += cos(pos.y * 4.5 - f * 0.8) * 0.02;
    gl_Position = ProjMat * ModelViewMat * vec4(pos, 1.0);

    vertexDistance = fog_distance(ModelViewMat, Position, FogShape);
    vertexColor = Color;
    rawCoord0 = UV0;
    texCoord0 = (TextureMat * vec4(UV0, 0.0, 1.0)).xy;
}
