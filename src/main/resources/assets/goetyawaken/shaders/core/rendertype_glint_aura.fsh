#version 150

#moj_import <fog.glsl>

uniform sampler2D Sampler0;

uniform vec4 ColorModulator;
uniform float FogStart;
uniform float FogEnd;
uniform float Time;

in float vertexDistance;
in vec4 vertexColor;
in vec2 texCoord0;
in vec2 rawCoord0;

out vec4 fragColor;

void main() {
    vec4 tex = texture(Sampler0, texCoord0);
    float t = Time / 24000.0;
    float scan = 0.5 + 0.25 * sin(rawCoord0.y * 6.0 - t * 5.0);
    float breathe = 0.9 + 0.1 * sin(t * 1.5);
    vec3 color = tex.rgb * (0.65 + scan * 0.35) * breathe;
    fragColor = vec4(color, tex.a) * vertexColor * ColorModulator * linear_fog_fade(vertexDistance, FogStart, FogEnd);
}
