#version 120

uniform sampler2D SceneSampler;
uniform sampler2D SceneDepthSampler;
uniform vec2 scene_size;
uniform vec2 viewport_origin;
uniform mat4 roof_matrix;
uniform mat4 inverse_roof_matrix;
uniform vec4 planes[130]; // y, deep, colour offset, raw layer alpha, in draw order
uniform int plane_count;
uniform vec2 roof_origin;
uniform vec2 roof_span;
uniform vec2 center;
uniform int fog_mode;
uniform float fog_density;
uniform vec3 main_color;
uniform vec3 fog_color;
#ifndef MIST_EMPTY_LIGHT
uniform sampler2D DiffuseSampler;
uniform vec2 tex_size;
uniform float fog_smooth;

vec4 cubic(float v) {
    vec4 n = vec4(1.0, 2.0, 3.0, 4.0) - v;
    vec4 s = n * n * n;
    float x = s.x;
    float y = s.y - 4.0 * s.x;
    float z = s.z - 4.0 * s.y + 6.0 * s.x;
    float w = 6.0 - x - y - z;
    return vec4(x, y, z, w) * (1.0/6.0);
}

vec4 textureBicubic(sampler2D sampler, vec2 texCoords) {
    vec2 invTexSize = 1.0 / tex_size;
    texCoords = texCoords * tex_size - 0.5;
    vec2 fxy = fract(texCoords);
    texCoords -= fxy;
    vec4 xcubic = cubic(fxy.x);
    vec4 ycubic = cubic(fxy.y);
    vec4 c = texCoords.xxyy + vec2(-0.5, 1.5).xyxy;
    vec4 s = vec4(xcubic.xz + xcubic.yw, ycubic.xz + ycubic.yw);
    vec4 off = c + vec4(xcubic.yw, ycubic.yw) / s;
    off *= invTexSize.xxyy;
    vec4 sample0 = texture2D(sampler, off.xz);
    vec4 sample1 = texture2D(sampler, off.yz);
    vec4 sample2 = texture2D(sampler, off.xw);
    vec4 sample3 = texture2D(sampler, off.yw);
    float sx = s.x/(s.x + s.y);
    float sy = s.z/(s.z + s.w);
    if (fog_smooth == 1) {
        sx = sx * sx * sx * (sx * (sx * 6 - 15) + 10);
        sy = sy * sy * sy * (sy * (sy * 6 - 15) + 10);
    }
    sample0 = mix(sample1, sample0, sx);
    sample2 = mix(sample3, sample2, sx);
    return mix(sample2, sample0, sy);
}
#endif

void main() {
    vec2 screen = (gl_FragCoord.xy - viewport_origin) / scene_size;
    vec2 ndc = screen * 2.0 - 1.0;
    vec4 near4 = inverse_roof_matrix * vec4(ndc, -1.0, 1.0);
    vec4 far4 = inverse_roof_matrix * vec4(ndc, 1.0, 1.0);
    vec3 start = near4.xyz / near4.w;
    vec3 ray = far4.xyz / far4.w - start;
    if (abs(ray.y) < 1e-12) discard;
    vec4 result = texture2D(SceneSampler, screen);
    float nearest = texture2D(SceneDepthSampler, screen).r;
    bool touched = false;
    for (int i = 0; i < 130; i++) {
        if (i >= plane_count) break;
        vec4 layer = planes[i];
        float t = (layer.x - start.y) / ray.y;
        if (t < 0.0 || t > 1.0) continue;
        vec3 hit = start + t * ray;
        vec2 uv = (hit.xz - roof_origin) / roof_span;
        if (any(lessThan(uv, vec2(0.0))) || any(greaterThan(uv, vec2(1.0)))) continue;
        float d = dot(uv - center, uv - center);
        d = clamp(d * 5.0, 0.0, 1.0);
        d = 1.0 - clamp(d * 2.0 - 1.0, 0.0, 1.0);
        float a = layer.w * d;
        if (a <= 0.0) continue;
        vec4 clip = roof_matrix * vec4(hit, 1.0);
        float depth = clip.z / clip.w * 0.5 + 0.5;
        if (depth < 0.0 || depth > nearest) continue;
#ifdef MIST_EMPTY_LIGHT
        vec4 mask = vec4(1.0, 0.0, 1.0, 0.0);
#else
        vec4 mask = textureBicubic(DiffuseSampler, uv);
#endif
        vec3 color = main_color * (layer.y < 0.0 ? mask.b : mask.r) + layer.z;
        float m = mix(mask.a, mask.g, clamp(layer.y, 0.0, 1.0));
        color = mix(color, vec3(1.0), m);
        float f = length(clip.xyz) * fog_density;
        f = fog_mode == 0 ? exp(-f) : exp(-(f * f));
        color = mix(color, fog_color, 1.0 - clamp(f, 0.0, 1.0));
        // RGBA8 source/factor conversion was the closest tested native blend model.
        // Backend rounding remains implementation dependent; this is not exact fusion.
        vec3 source = floor(clamp(color, 0.0, 1.0) * 255.0 + 0.5) / 255.0;
        float factor = floor(a * 255.0 + 0.5) / 255.0;
        result.rgb = floor(clamp(mix(result.rgb, source, factor), 0.0, 1.0) * 255.0 + 0.5) / 255.0;
        result.a = a; // caller uses the last layer's alpha, never accumulated opacity
        nearest = depth;
        touched = true;
    }
    if (!touched) discard;
    gl_FragColor = result;
    gl_FragDepth = nearest;
}
