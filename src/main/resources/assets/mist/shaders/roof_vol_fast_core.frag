#version 330 core

uniform sampler2D SceneDepthSampler;
uniform vec2 viewport_origin;
uniform vec3 cam_pos;
uniform vec3 proj_params;
uniform vec2 slab_y;
uniform vec3 densities;
uniform float volume_strength;
uniform vec3 top_color;
uniform vec3 mid_color;
uniform vec3 bot_color;
uniform vec3 upper_fog_color;
uniform int include_below;
uniform float far_dist;

#ifndef MIST_EMPTY_LIGHT
uniform sampler2D DiffuseSampler;
uniform sampler2D TileMaskSampler;
uniform vec2 roof_origin;
uniform vec2 inv_roof_span;
#endif

in vec3 vRay;
out vec4 fragColor;

float antideriv(float s, float dIn, float bumpA) {
    float s2 = s * s;
    return 0.5 * dIn * s2 + bumpA * s2 * s * (0.33333333 - 0.5 * s + 0.2 * s2);
}

float sigmaAt(float s, float dIn, float bumpA) {
    float om = 1.0 - s;
    return dIn * s + bumpA * s * s * om * om;
}

void main() {
    float yBot = slab_y.x;
    float yTop = slab_y.y;
    float camY = cam_pos.y;

    // Early direction rejection before touching SceneDepthSampler.
    if (include_below != 0) {
        if (camY >= yTop && vRay.y >= 0.0) discard;
    } else {
        if (camY <= yBot && vRay.y <= 0.0) discard;
    }

    float rayLenPerZ = length(vRay);
    vec3 dir = vRay / rayLenPerZ;

    float dIn = densities.x;
    float bumpA = densities.y;
    float upperD = densities.z;

    // Below the ceiling, discard rays whose slab entry is already completely hidden
    // by interior Mist (exp(-d_in * t0) < 0.0015) before sampling SceneDepthSampler.
    if (include_below == 0 && camY < yBot) {
        float tEntry = (yBot - camY) / dir.y;
        if (tEntry * dIn * volume_strength > 6.5) discard;
    }

    ivec2 fragCoord = ivec2(gl_FragCoord.xy - viewport_origin);
    float sceneDepth = texelFetch(SceneDepthSampler, fragCoord, 0).r;
    bool isSky = sceneDepth >= 0.999999;
    float sceneDist;
    if (isSky) {
        sceneDist = far_dist;
    } else {
        float denom = (sceneDepth * 2.0 - 1.0) + proj_params.x;
        float viewZ = proj_params.y / min(denom, -1e-6);
        sceneDist = max(0.0, viewZ * rayLenPerZ);
    }

    // World-pinned 3D intersection of ray P(t) = cam_pos + t * dir with y in [yBot, yTop].
    float tSlab0 = 0.0;
    float tSlab1 = 0.0;
    if (abs(dir.y) > 1e-5) {
        float invDy = 1.0 / dir.y;
        float ta = (yBot - camY) * invDy;
        float tb = (yTop - camY) * invDy;
        tSlab0 = max(0.0, min(ta, tb));
        tSlab1 = min(sceneDist, max(ta, tb));
    } else if (camY >= yBot && camY <= yTop) {
        tSlab0 = 0.0;
        tSlab1 = sceneDist;
    }

    float slabLen = max(0.0, tSlab1 - tSlab0);
    float tauSlab = 0.0;
    float sRep = 0.5;
    float wEnd = 0.5;
    if (slabLen > 0.0) {
        float slabH = max(yTop - yBot, 1e-4);
        float invH = 1.0 / slabH;
        float y0 = camY + tSlab0 * dir.y;
        float y1 = camY + tSlab1 * dir.y;
        float s0 = clamp((yTop - y0) * invH, 0.0, 1.0);
        float s1 = clamp((yTop - y1) * invH, 0.0, 1.0);
        float ds = s1 - s0;
        if (abs(ds) > 1e-4) {
            tauSlab = abs(antideriv(s1, dIn, bumpA) - antideriv(s0, dIn, bumpA))
                    * slabH / abs(dir.y);
        } else {
            tauSlab = sigmaAt(0.5 * (s0 + s1), dIn, bumpA) * slabLen;
        }
        tauSlab *= volume_strength;
        wEnd = 0.5 / (1.0 + 0.5 * tauSlab);
        sRep = mix(s0, s1, wEnd);
    }

    // Interior Mist below yBot (active when fixed-function Mist fog is off).
    float tauBelow = 0.0;
    if (include_below != 0) {
        float tBel0 = 0.0;
        float tBel1 = 0.0;
        if (dir.y < -1e-5) {
            tBel0 = max(0.0, (yBot - camY) / dir.y);
            tBel1 = sceneDist;
        } else if (dir.y > 1e-5) {
            if (camY < yBot) {
                tBel0 = 0.0;
                tBel1 = min(sceneDist, (yBot - camY) / dir.y);
            }
        } else if (camY < yBot) {
            tBel0 = 0.0;
            tBel1 = sceneDist;
        }
        tauBelow = dIn * max(0.0, tBel1 - tBel0) * volume_strength;
    }

    if (tauSlab <= 1e-5 && tauBelow <= 1e-5) discard;

    vec3 slabCol = (sRep < 0.5)
            ? mix(top_color, mid_color, sRep * 2.0)
            : mix(mid_color, bot_color, (sRep - 0.5) * 2.0);

#ifndef MIST_EMPTY_LIGHT
    if (slabLen > 0.0) {
        float tRep = mix(tSlab0, tSlab1, wEnd);
        vec2 hitXZ = cam_pos.xz + tRep * dir.xz;
        vec2 uv = (hitXZ - roof_origin) * inv_roof_span;
        if (uv.x >= 0.0 && uv.x <= 1.0 && uv.y >= 0.0 && uv.y <= 1.0) {
            if (texture(TileMaskSampler, uv).r >= 0.5) {
                vec4 mask = texture(DiffuseSampler, uv);
                float shade = mix(mask.b, mask.r, sRep);
                float glow = mix(mask.a, mask.g, sRep);
                slabCol = mix(slabCol * mix(1.0, shade, 0.5), vec3(1.0), glow);
            }
        }
    }
#endif

    vec3 acc;
    float finalAlpha;

    if (include_below != 0) {
        float slabAlpha = 1.0 - exp(-tauSlab);
        float belowAlpha = 1.0 - exp(-tauBelow);
        if (dir.y <= 0.0) {
            acc = slabAlpha * slabCol + (1.0 - slabAlpha) * belowAlpha * bot_color;
        } else {
            acc = belowAlpha * bot_color + (1.0 - belowAlpha) * slabAlpha * slabCol;
        }
        finalAlpha = 1.0 - (1.0 - slabAlpha) * (1.0 - belowAlpha);

        // Smooth upper-air horizon fade (GL_EXP2 at upper_density) into horizon sky fog.
        float omS = 1.0 - sRep;
        float tAir = tSlab0 + omS * omS * (slabLen * wEnd);
        if (tAir > 0.0) {
            float fdUp = tAir * upperD;
            float fUp = exp(-(fdUp * fdUp));
            acc = mix(upper_fog_color * finalAlpha, acc, fUp);
        }
    } else {
        if (slabLen <= 0.0) discard;
        float att = exp(-dIn * tSlab0 * volume_strength);
        vec3 ceilCol = mix(bot_color, slabCol, att);
        float tauEff = isSky ? tauSlab : max(0.0, tauSlab - dIn * slabLen * volume_strength);
        finalAlpha = 1.0 - exp(-tauEff);
        if (finalAlpha <= 1e-5) discard;
        acc = finalAlpha * ceilCol;
    }

    fragColor = vec4(clamp(acc, 0.0, 1.0), clamp(finalAlpha, 0.0, 1.0));
}
