#version 150

in vec2 TexCoord;
in vec4 FragColor;

uniform sampler2D Sampler0;

out vec4 OutColor;

void main() {
    // Four samples per axis inside the current framebuffer pixel: true 4x4
    // SSAA rather than a post-process blur. Derivatives account for every
    // combination of Minecraft GUI scale and ClickGUI animation scale.
    vec2 dx = dFdx(TexCoord);
    vec2 dy = dFdy(TexCoord);
    float coverage = 0.0;
    for (int sampleY = 0; sampleY < 4; sampleY++) {
        for (int sampleX = 0; sampleX < 4; sampleX++) {
            float offsetX = (float(sampleX) + 0.5) / 4.0 - 0.5;
            float offsetY = (float(sampleY) + 0.5) / 4.0 - 0.5;
            coverage += texture(Sampler0, TexCoord + dx * offsetX + dy * offsetY).a;
        }
    }
    coverage /= 16.0;
    vec4 color = vec4(FragColor.rgb, FragColor.a * coverage);
    if (color.a <= 0.001) {
        discard;
    }
    OutColor = color;
}
