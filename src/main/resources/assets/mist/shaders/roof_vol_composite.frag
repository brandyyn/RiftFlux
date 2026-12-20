#version 120

uniform sampler2D RoofSampler;
uniform sampler2D RoofDepthSampler;
uniform vec2 roof_size;
uniform vec2 scene_size;
uniform vec2 viewport_origin;

void main() {
    vec2 uv = (gl_FragCoord.xy - viewport_origin) / scene_size;
    // RoofSampler uses GL_LINEAR: a single hardware bilinear tap immediately discards
    // empty pixels (all 4 neighbors alpha == 0) and resolves opaque interior roof pixels
    // (~95%+ of covered area) without 4 manual color fetches.
    vec4 lin = texture2D(RoofSampler, uv);
    if (lin.a <= 0.0) discard;
    if (lin.a >= 0.995) {
        gl_FragColor = lin;
        gl_FragDepth = texture2D(RoofDepthSampler, uv).r;
        return;
    }

    // Thin silhouette / horizon edge: sample exact texel centers for edge-aware weights.
    vec2 p = uv * roof_size - 0.5;
    vec2 base = floor(p);
    vec2 f = fract(p);

    vec2 maxCoord = roof_size - 1.0;
    vec2 invSize = 1.0 / roof_size;
    vec2 u00 = (clamp(base, vec2(0.0), maxCoord) + 0.5) * invSize;
    vec2 u10 = (clamp(base + vec2(1.0, 0.0), vec2(0.0), maxCoord) + 0.5) * invSize;
    vec2 u01 = (clamp(base + vec2(0.0, 1.0), vec2(0.0), maxCoord) + 0.5) * invSize;
    vec2 u11 = (clamp(base + vec2(1.0, 1.0), vec2(0.0), maxCoord) + 0.5) * invSize;

    vec4 c00 = texture2D(RoofSampler, u00);
    vec4 c10 = texture2D(RoofSampler, u10);
    vec4 c01 = texture2D(RoofSampler, u01);
    vec4 c11 = texture2D(RoofSampler, u11);

    float w00 = c00.a > 0.0 ? (1.0 - f.x) * (1.0 - f.y) : 0.0;
    float w10 = c10.a > 0.0 ? f.x * (1.0 - f.y) : 0.0;
    float w01 = c01.a > 0.0 ? (1.0 - f.x) * f.y : 0.0;
    float w11 = c11.a > 0.0 ? f.x * f.y : 0.0;

    float total = w00 + w10 + w01 + w11;
    if (total <= 0.0) discard;

    if (total >= 0.9999) {
        gl_FragColor = lin;
        gl_FragDepth = texture2D(RoofDepthSampler, uv).r;
        return;
    }

    vec4 roof = (c00 * w00 + c10 * w10 + c01 * w01 + c11 * w11) / total;
    float d;
    if (roof.a >= 0.95) {
        d = 1.0;
        if (w00 > 0.0) d = min(d, texture2D(RoofDepthSampler, u00).r);
        if (w10 > 0.0) d = min(d, texture2D(RoofDepthSampler, u10).r);
        if (w01 > 0.0) d = min(d, texture2D(RoofDepthSampler, u01).r);
        if (w11 > 0.0) d = min(d, texture2D(RoofDepthSampler, u11).r);
    } else {
        d = 0.0;
        if (w00 > 0.0) d = max(d, texture2D(RoofDepthSampler, u00).r);
        if (w10 > 0.0) d = max(d, texture2D(RoofDepthSampler, u10).r);
        if (w01 > 0.0) d = max(d, texture2D(RoofDepthSampler, u01).r);
        if (w11 > 0.0) d = max(d, texture2D(RoofDepthSampler, u11).r);
    }

    gl_FragColor = roof;
    gl_FragDepth = d;
}
