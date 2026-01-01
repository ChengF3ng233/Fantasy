#version 120

uniform vec2 rectSize;
uniform vec4 color;
uniform vec4 radius;

float roundSDF(vec2 p, vec2 b, float r) {
    return length(max(abs(p) - b, 0.0)) - r;
}

void main() {
    vec2 rectHalf = rectSize * 0.5;
    vec2 pos = gl_TexCoord[0].st * rectSize;
    float realRadius = 0.0;

    if (pos.x < rectHalf.x) {
        if (pos.y <= rectHalf.y) {
            realRadius = radius.x;
        } else {
            realRadius = radius.w;
        }
    } else {
        if (pos.y <= rectHalf.y) {
            realRadius = radius.y;
        } else {
            realRadius = radius.z;
        }
    }

    float smoothedAlpha =
        (1.0 - smoothstep(
            0.0,
            1.0,
            roundSDF(rectHalf - pos, rectHalf - realRadius - 1.0, realRadius)
        )) * color.a;

    gl_FragColor = vec4(color.rgb, smoothedAlpha);
}
