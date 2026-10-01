#version 330 core

in vec2 v_UV;
in vec3 v_EyePos;
in float v_Factor;

uniform sampler2D u_Tex;
uniform vec4 u_ColorMult;
uniform vec4 u_FogParams; // linear: x=-1/(end-start), y=end/(end-start); exp/exp2: z=density; w=mode
uniform vec4 u_FogColor;
uniform bool u_FogEnabled;
uniform float u_Opacity;
uniform bool u_KeepStarBrightness;
uniform sampler2D u_CloudScene;
uniform sampler2D u_CloudDepth;
uniform vec2 u_SceneSize;
uniform vec3 u_SkyBackground;

out vec4 fragColor;

void main() {
    vec4 texel = texture(u_Tex, v_UV);
    if (texel.a < 0.1) discard;
    vec4 color = texel * u_ColorMult;
    color.rgb *= v_Factor;

    if (u_FogEnabled) {
        float fogCoord = length(v_EyePos);
        float f;
        if (u_FogParams.w == 0.0) {
            f = fogCoord * u_FogParams.x + u_FogParams.y;
        } else if (u_FogParams.w == 1.0) {
            f = exp(-u_FogParams.z * fogCoord);
        } else {
            float d = u_FogParams.z * fogCoord;
            f = exp(-d * d);
        }
        color.rgb = mix(u_FogColor.rgb, color.rgb, clamp(f, 0.0, 1.0));
    }

    color.a *= u_Opacity;
    if (u_KeepStarBrightness) {
        vec2 sceneUV = gl_FragCoord.xy / u_SceneSize;
        // Sample depth before the cloud prepass writes it. Only unobstructed sky
        // contributes star detail; foreground terrain cannot supply highlights.
        if (texture(u_CloudDepth, sceneUV).r == 1.0) {
            vec3 scene = texture(u_CloudScene, sceneUV).rgb;
            vec3 detail = max(scene - u_SkyBackground, vec3(0.0));
            float starPoint = smoothstep(0.03, 0.15, max(detail.r, max(detail.g, detail.b)));
            // Alpha blending would remove alpha * detail from the background star.
            // Supplying that detail in the cloud colour restores the lost brightness.
            color.rgb += detail * starPoint;
        }
    }
    fragColor = color;
}
