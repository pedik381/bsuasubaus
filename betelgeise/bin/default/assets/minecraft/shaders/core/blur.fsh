#version 150

in vec2 FragCoord;
in vec2 TexCoord;
in vec4 FragColor;

uniform sampler2D Sampler0;
uniform vec2 Size;
uniform vec4 Radius;
uniform float Smoothness;
uniform float BlurRadius;

out vec4 OutColor;

const float DPI = 6.28318530718;
const float STEP = DPI / 16.0;

float rdist(vec2 pos, vec2 size, vec4 radius) {
    radius.xy = (pos.x > 0.0) ? radius.xy : radius.wz;
    radius.x  = (pos.y > 0.0) ? radius.x : radius.y;
    vec2 v = abs(pos) - size + radius.x;
    return min(max(v.x, v.y), 0.0) + length(max(v, 0.0)) - radius.x;
}

float ralpha(vec2 size, vec2 coord, vec4 radius, float smoothness) {
    vec2 center = size * 0.5;
    float dist = rdist(center - (coord * size), center - 1.0, radius);
    return 1.0 - smoothstep(1.0 - smoothness, 1.0, dist);
}

void main() {
    float alpha = ralpha(Size, FragCoord, Radius, Smoothness);
    if (alpha <= 0.005) {
        discard;
    }

    vec2 texelSize = 1.0 / textureSize(Sampler0, 0);
    vec2 multiplier = BlurRadius * texelSize;
    
    vec3 average = vec3(0.0);
    float totalWeight = 0.0;

    for (float d = 0.0; d < DPI; d += STEP) {
        for (float i = 0.2; i <= 1.0; i += 0.2) {
            vec2 offset = vec2(cos(d), sin(d)) * multiplier * i;
            vec2 sampleCoord = clamp(TexCoord + offset, 0.001, 0.999);
            average += texture(Sampler0, sampleCoord).rgb;
            totalWeight += 1.0;
        }
    }
    
    average /= totalWeight;

    OutColor = vec4(average, alpha) * FragColor;
}