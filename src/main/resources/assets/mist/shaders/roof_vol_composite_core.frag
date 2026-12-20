#version 330 core

uniform sampler2D RoofSampler;
uniform sampler2D RoofDepthSampler;
uniform vec2 roof_size;
uniform vec2 scene_size;
uniform vec2 viewport_origin;

out vec4 fragColor;

void main() {
    vec2 uv = (gl_FragCoord.xy - viewport_origin) / scene_size;
    vec4 lin = texture(RoofSampler, uv);
    if (lin.a <= 0.0) discard;
    ivec2 maxCoord = ivec2(roof_size) - ivec2(1);
    if (lin.a >= 0.995) {
        fragColor = lin;
        gl_FragDepth = texelFetch(RoofDepthSampler, clamp(ivec2(uv * roof_size), ivec2(0), maxCoord), 0).r;
        return;
    }

    vec2 p = uv * roof_size - 0.5;
    vec2 base = floor(p);
    vec2 f = fract(p);

    ivec2 ib = ivec2(base);
    ivec2 i00 = clamp(ib, ivec2(0), maxCoord);
    ivec2 i10 = clamp(ib + ivec2(1, 0), ivec2(0), maxCoord);
    ivec2 i01 = clamp(ib + ivec2(0, 1), ivec2(0), maxCoord);
    ivec2 i11 = clamp(ib + ivec2(1, 1), ivec2(0), maxCoord);

    vec4 c00 = texelFetch(RoofSampler, i00, 0);
    vec4 c10 = texelFetch(RoofSampler, i10, 0);
    vec4 c01 = texelFetch(RoofSampler, i01, 0);
    vec4 c11 = texelFetch(RoofSampler, i11, 0);

    float w00 = c00.a > 0.0 ? (1.0 - f.x) * (1.0 - f.y) : 0.0;
    float w10 = c10.a > 0.0 ? f.x * (1.0 - f.y) : 0.0;
    float w01 = c01.a > 0.0 ? (1.0 - f.x) * f.y : 0.0;
    float w11 = c11.a > 0.0 ? f.x * f.y : 0.0;

    float total = w00 + w10 + w01 + w11;
    if (total <= 0.0) discard;

    if (total >= 0.9999) {
        fragColor = lin;
        gl_FragDepth = texelFetch(RoofDepthSampler, clamp(ivec2(uv * roof_size), ivec2(0), maxCoord), 0).r;
        return;
    }

    vec4 roof = (c00 * w00 + c10 * w10 + c01 * w01 + c11 * w11) / total;
    float d;
    if (roof.a >= 0.95) {
        d = 1.0;
        if (w00 > 0.0) d = min(d, texelFetch(RoofDepthSampler, i00, 0).r);
        if (w10 > 0.0) d = min(d, texelFetch(RoofDepthSampler, i10, 0).r);
        if (w01 > 0.0) d = min(d, texelFetch(RoofDepthSampler, i01, 0).r);
        if (w11 > 0.0) d = min(d, texelFetch(RoofDepthSampler, i11, 0).r);
    } else {
        d = 0.0;
        if (w00 > 0.0) d = max(d, texelFetch(RoofDepthSampler, i00, 0).r);
        if (w10 > 0.0) d = max(d, texelFetch(RoofDepthSampler, i10, 0).r);
        if (w01 > 0.0) d = max(d, texelFetch(RoofDepthSampler, i01, 0).r);
        if (w11 > 0.0) d = max(d, texelFetch(RoofDepthSampler, i11, 0).r);
    }

    fragColor = roof;
    gl_FragDepth = d;
}
