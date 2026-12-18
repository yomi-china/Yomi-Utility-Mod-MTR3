#version 150

uniform sampler2D Sampler0;
uniform vec4 ColorModulator;

in vec4 vertexColor;
in vec2 texCoord0;

out vec4 fragColor;

void main() {
    float dist = texture(Sampler0, texCoord0).r;
    float halfWidth = max(0.5 * fwidth(dist), 0.0001);
    float coverage = smoothstep(0.5 - halfWidth, 0.5 + halfWidth, dist);

    vec4 color = vertexColor * ColorModulator;
    color.a *= coverage;
    if (color.a < 0.004) {
        discard;
    }
    fragColor = color;
}
