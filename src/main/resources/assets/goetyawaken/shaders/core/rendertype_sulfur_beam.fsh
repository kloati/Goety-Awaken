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
    float t = Time / 24000.0;
    float v = rawCoord0.y;
    float u = rawCoord0.x + sin(v * 6.0 + t * 20.0) * 0.02;
    vec4 tex = texture(Sampler0, vec2(u, texCoord0.y));
    float flow = 0.5 + 0.5 * sin(v * 10.0 - t * 26.0);
    float flow2 = 0.5 + 0.5 * sin(v * 19.0 - t * 40.0);
    float pulse = 0.5 + 0.5 * sin(v * 3.0 - t * 7.0);
    float edge = clamp(1.0 - abs(rawCoord0.x - 0.5) * 2.0, 0.0, 1.0);
    edge = edge * edge;
    float breathe = 0.9 + 0.1 * sin(t * 3.0);
    vec3 darkBlood = vec3(0.55, 0.35, 0.35);
    vec3 blood = vec3(1.0, 0.85, 0.85);
    vec3 warm = vec3(1.05, 0.95, 0.9);
    vec3 tint = mix(darkBlood, mix(blood, warm, flow2 * 0.5), edge * 0.55 + 0.45);
    vec3 color = tex.rgb * tint * (0.72 + flow * 0.24 + pulse * 0.08) * breathe;
    fragColor = vec4(color, tex.a) * vertexColor * ColorModulator * linear_fog_fade(vertexDistance, FogStart, FogEnd);
}
