#version 120
uniform sampler2D RoofSampler;
uniform sampler2D RoofDepthSampler;
uniform sampler2D RoofAlphaSampler;
uniform sampler2D SceneSampler;
uniform sampler2D SceneDepthSampler;
uniform vec2 roof_size;
uniform vec2 scene_size;
uniform vec2 viewport_origin;

// Bilinear reconstruction guided by the full-resolution opaque depth. Neighbours
// behind foreground geometry do not paint over that geometry or occlude clouds.
void gather(vec2 pixel, float spatial, float opaqueDepth, inout vec4 roof,
        inout float lastAlpha, inout float total, inout float nearestDepth) {
    vec2 uv = (clamp(pixel, vec2(0.0), roof_size - 1.0) + 0.5) / roof_size;
    vec4 c = texture2D(RoofSampler, uv);
    float d = texture2D(RoofDepthSampler, uv).r;
    if (c.a > 0.0 && d > opaqueDepth) return;
    float neighbourDepth = texture2D(SceneDepthSampler, uv).r;
    float weight = spatial / (1.0 + abs(neighbourDepth - opaqueDepth) * 100000.0);
    roof += c * weight;
    lastAlpha += texture2D(RoofAlphaSampler, uv).r * weight;
    total += weight;
    if (c.a > 0.0 && weight > 0.0) nearestDepth = min(nearestDepth, d);
}

void main() {
    vec2 uv = (gl_FragCoord.xy - viewport_origin) / scene_size;
    float opaqueDepth = texture2D(SceneDepthSampler, uv).r;
    vec2 p = uv * roof_size - 0.5;
    vec2 base = floor(p), f = fract(p);
    vec4 roof = vec4(0.0);
    float lastAlpha = 0.0, total = 0.0, depth = 1.0;
    gather(base, (1.0-f.x)*(1.0-f.y), opaqueDepth, roof, lastAlpha, total, depth);
    gather(base+vec2(1.0,0.0), f.x*(1.0-f.y), opaqueDepth, roof, lastAlpha, total, depth);
    gather(base+vec2(0.0,1.0), (1.0-f.x)*f.y, opaqueDepth, roof, lastAlpha, total, depth);
    gather(base+vec2(1.0,1.0), f.x*f.y, opaqueDepth, roof, lastAlpha, total, depth);
    if (total <= 0.0 || roof.a <= 0.0) discard;
    roof /= total;
    vec3 scene = texture2D(SceneSampler, uv).rgb;
    gl_FragColor = vec4(roof.rgb + scene * (1.0-roof.a), lastAlpha/total);
    gl_FragDepth = depth;
}
