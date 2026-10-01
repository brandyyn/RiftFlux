#version 120

uniform sampler2D DiffuseSampler;
uniform sampler2D LightmapSampler;
uniform float fog_density;
uniform int fog_mode;
uniform vec3 fog_color;
uniform vec2 viewport_origin;
uniform vec2 viewport_size;

void main() {
    vec4 surface = texture2D(DiffuseSampler, gl_TexCoord[0].st) * gl_Color;
    // Preserve the material's cutout holes and transparency.
    if (surface.a <= 0.1) discard;
    surface.rgb *= texture2D(LightmapSampler, gl_TexCoord[1].st).rgb;
    // Reconstruct the rendered point, independent of chunk/display-list model transforms.
    // Include x/y so off-centre water has the same radial fog as the rest of the world.
    vec2 ndc = (gl_FragCoord.xy - viewport_origin) / viewport_size * 2.0 - 1.0;
    vec4 eye = gl_ProjectionMatrixInverse * vec4(ndc, gl_FragCoord.z * 2.0 - 1.0, 1.0);
    float distance = length(eye.xyz / eye.w);
    float opticalDepth = distance * fog_density;
    float visibility = exp(-(fog_mode == 0 ? opticalDepth : opticalDepth * opticalDepth));
    visibility = clamp(visibility, 0.0, 1.0);
    // The opaque terrain and atmosphere behind water are already fogged. Fog
    // changes the surface colour, not its coverage: increasing alpha with distance
    // would apply mist again to that background and wash out the shoreline.
    gl_FragColor = vec4(mix(fog_color, surface.rgb, visibility), surface.a);
}
