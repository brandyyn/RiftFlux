package com.voidsrift.riftflux.client;

/** Replaces only the ordinary fog contribution, before bloom and grading consume the scene. */
final class PostProcessAtmosphereShader {
    private PostProcessAtmosphereShader() {}

    static String fragment(boolean triangle) {
        String source = "#version 120\n"
                + "uniform sampler2D uScene;\nuniform sampler2D uDepth;\nuniform sampler2D uCelestialSky;\n"
                + "uniform vec3 uSourceFog; uniform vec2 uFogTreatment;\n"
                + "uniform float uNearPlane, uFarPlane, uProjectionScaleX, uProjectionScaleY;\n"
                + "uniform float uProjectionOffsetX, uProjectionOffsetY, uProjectionValid;\n"
                + "uniform float uFogStart, uFogEnd, uFogValid;\n"
                + "varying vec2 vTexCoord;\n"
                + "void main() {\n"
                + " vec2 uv = vTexCoord; vec4 scene = texture2D(uScene, uv);\n"
                + " float depth = texture2D(uDepth, uv).r;\n"
                + " if (depth < 1.0 && uFogValid > 0.5 && uProjectionValid > 0.5) {\n"
                + "  vec2 ray = (uv * 2.0 - 1.0 + vec2(uProjectionOffsetX,uProjectionOffsetY)) / vec2(uProjectionScaleX,uProjectionScaleY);\n"
                + "  float z = (2.0*uNearPlane*uFarPlane) / max(uFarPlane+uNearPlane-(depth*2.0-1.0)*(uFarPlane-uNearPlane),0.000001);\n"
                + "  float fog = clamp((z*sqrt(1.0+dot(ray,ray))-uFogStart)/max(uFogEnd-uFogStart,0.001),0.0,1.0);\n"
                + "  if (fog > 0.0) {\n"
                + "   vec3 sky = texture2D(uCelestialSky, uv).rgb;\n"
                + "   vec3 target = mix(sky,vec3(dot(sky,vec3(0.299,0.587,0.114))),uFogTreatment.x)*(1.0-uFogTreatment.y);\n"
                + "   scene.rgb = clamp(scene.rgb + fog*(target-uSourceFog),0.0,1.0);\n"
                + "  }\n"
                + " }\n"
                + " gl_FragColor = scene;\n}\n";
        return triangle ? source.replace("#version 120", "#version 330 core")
                .replace("varying vec2 vTexCoord;", "in vec2 vTexCoord; out vec4 rf_FragColor;")
                .replace("texture2D(", "texture(").replace("gl_FragColor", "rf_FragColor") : source;
    }
}
