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
    float u = rawCoord0.x;
    float v = rawCoord0.y;
    float flow = 0.5 + 0.5 * sin(v * 8.0 - t * 8.0);
    float flow2 = 0.5 + 0.5 * sin(v * 14.0 - t * 12.0);
    float pulse = 0.5 + 0.5 * sin(v * 2.0 - t * 3.0);
    float edge = clamp(1.0 - abs(u - 0.25) * 4.0, 0.0, 1.0);
    edge = edge * edge;
    float breathe = 0.9 + 0.1 * sin(t * 2.0);
    vec3 tint = mix(vec3(0.9, 0.7, 1.0), vec3(0.45, 0.5, 1.0), 0.5 + 0.5 * sin(v * 2.5 - t * 1.5));
    vec3 color = tex.rgb * tint * (0.55 + flow * 0.25 + flow2 * 0.1 + pulse * 0.06) * (0.6 + edge * 0.4) * breathe;
    fragColor = vec4(color, tex.a) * vertexColor * ColorModulator * linear_fog_fade(vertexDistance, FogStart, FogEnd);
}
