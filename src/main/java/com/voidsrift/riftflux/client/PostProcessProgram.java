package com.voidsrift.riftflux.client;

import org.lwjgl.opengl.GL20;

/** Locations and last uploads belong to a program, including across pass switches. */
final class PostProcessProgram {
    final int id;
    final boolean triangle;
    final int textureUnits;
    final PostProcessDimensionSettings constantSettings;
    int cachedSourceWidth = -1;
    int cachedSourceHeight = -1;
    int uniformScene = -1;
    int uniformCelestialSky = -1, uniformHandDepth = -1;
    int uniformDiffuseSky = -1, uniformSourceFog = -1, uniformFogTreatment = -1;
    int uniformCelestialBackground = -1;
    int uniformCloudPlane = -1;
    int uniformCloudBeforeDepth = -1;
    int uniformCloudAfterDepth = -1;
    int uniformCloudStarsVisible = -1;
    int uniformBloomTexture = -1;
    int uniformDepth = -1;
    int uniformNearPlane = -1;
    int uniformFarPlane = -1;
    int uniformProjectionScaleX = -1;
    int uniformProjectionScaleY = -1;
    int uniformProjectionOffsetX = -1;
    int uniformProjectionOffsetY = -1;
    int uniformProjectionValid = -1;
    int uniformFogStart = -1;
    int uniformFogEnd = -1;
    int uniformFogValid = -1;
    int uniformFogDepthBounds = -1;
    int uniformProjInv = -1;
    int uniformMistFog = -1;
    int uniformMistFogSquared = -1;
    int uniformMistBloomHaloFix = -1;
    int uniformEntityBefore0 = -1;
    int uniformEntityAfter0 = -1;
    int uniformEntityBefore1 = -1;
    int uniformEntityAfter1 = -1;
    int uniformEntityMaskValid = -1;
    int uniformEntityDepthCompact = -1;
    int uniformEntityMaskRendering = -1;
    int uniformTexelSize = -1;
    int uniformSceneTexelSize = -1;
    int uniformGradeAffine = -1;
    int uniformGradeLinear = -1;
    int uniformGradeShadow = -1;
    int uniformGradeShadowLuma = -1;
    int uniformGammaPolynomial = -1;
    int uniformBloomLogStrength = -1;
    int uniformSaturation = -1;
    int uniformVibrancy = -1;
    int uniformLuminosity = -1;
    int uniformRedMultiplier = -1;
    int uniformGreenMultiplier = -1;
    int uniformBlueMultiplier = -1;
    int uniformColorGradeShadowProtection = -1;
    int uniformBloomStrength = -1;
    int uniformBloomThreshold = -1;
    int uniformBloomRadius = -1;
    int uniformCelestialBloomStrength = -1;
    int uniformCelestialBloomThreshold = -1;
    int uniformCelestialBloomRadius = -1;
    int uniformSkyStarBrightness = -1;
    int uniformSkyStarOnlyGate = -1;
    int uniformCelestialAtmosphereOnly = -1;
    int uniformCelestialFogMask = -1;
    int uniformApplyColorGrade = -1;
    int uniformApplyBloom = -1;
    int uniformCelestialOnly = -1;
    int uniformBloomPass = -1;
    int uniformFiveTapBloom = -1;
    int uniformPixelCenterBloomPass = -1;
    int uniformUseBloomTexture = -1;
    boolean samplerUniformsUploaded;
    int cachedUniformWidth = -1;
    int cachedUniformHeight = -1;
    float cachedSkyStarBrightness = Float.NaN;
    float cachedSkyStarOnlyGate = Float.NaN;
    private float cachedCelestialBackgroundRed = Float.NaN;
    private float cachedCelestialBackgroundGreen = Float.NaN;
    private float cachedCelestialBackgroundBlue = Float.NaN;
    float cachedApplyColorGrade = Float.NaN;
    float cachedApplyBloom = Float.NaN;
    // Per linked program. Negative values force the first upload, even for all-zero masks.
    int cachedAtmosphereFlags = -1;
    int cachedEntityFlags = -1;
    float cachedCelestialOnly = Float.NaN;
    float cachedUseBloomTexture = Float.NaN;
    float cachedBloomPass = Float.NaN;
    float cachedFiveTapBloom = Float.NaN;
    float cachedPixelCenterBloomPass = Float.NaN;
    float cachedNearPlane = Float.NaN;
    long projectionRevision = -1L;
    float cachedFarPlane = Float.NaN;
    float cachedProjectionScaleX = Float.NaN;
    float cachedProjectionScaleY = Float.NaN;
    float cachedProjectionOffsetX = Float.NaN;
    float cachedProjectionOffsetY = Float.NaN;
    float cachedProjectionValid = Float.NaN;
    float cachedFogStart = Float.NaN;
    float cachedFogEnd = Float.NaN;
    float cachedFogValid = Float.NaN;
    float cachedMistFogSquared = Float.NaN;
    float cachedMistBloomHaloFix = Float.NaN;

    private float lastFogRed = Float.NaN, lastFogGreen = Float.NaN, lastFogBlue = Float.NaN;
    private float lastFogDesaturation = Float.NaN, lastFogDarkness = Float.NaN;
    private float lastCloudX = Float.NaN, lastCloudY = Float.NaN, lastCloudZ = Float.NaN, lastCloudW = Float.NaN;
    private float lastFogBoundX = Float.NaN, lastFogBoundY = Float.NaN, lastFogBoundZ = Float.NaN, lastFogBoundW = Float.NaN;
    private float lastProjInvX = Float.NaN, lastProjInvY = Float.NaN, lastProjInvZ = Float.NaN, lastProjInvW = Float.NaN;

    void uploadCloudPlane(float x, float y, float z, float w) {
        if (uniformCloudPlane < 0 || (x == lastCloudX && y == lastCloudY && z == lastCloudZ && w == lastCloudW)) return;
        GL20.glUniform4f(uniformCloudPlane, x, y, z, w);
        lastCloudX = x; lastCloudY = y; lastCloudZ = z; lastCloudW = w;
    }

    void uploadFogDepthBounds(float x, float y, float z, float w) {
        if (uniformFogDepthBounds < 0 || (x == lastFogBoundX && y == lastFogBoundY && z == lastFogBoundZ && w == lastFogBoundW)) return;
        GL20.glUniform4f(uniformFogDepthBounds, x, y, z, w);
        lastFogBoundX = x; lastFogBoundY = y; lastFogBoundZ = z; lastFogBoundW = w;
    }

    void uploadProjInv(float x, float y, float z, float w) {
        if (uniformProjInv < 0 || (x == lastProjInvX && y == lastProjInvY && z == lastProjInvZ && w == lastProjInvW)) return;
        GL20.glUniform4f(uniformProjInv, x, y, z, w);
        lastProjInvX = x; lastProjInvY = y; lastProjInvZ = z; lastProjInvW = w;
    }

    void uploadFogInputs(float red, float green, float blue, float desaturation, float darkness) {
        if (uniformSourceFog >= 0 && (red != lastFogRed || green != lastFogGreen || blue != lastFogBlue)) {
            GL20.glUniform3f(uniformSourceFog, red, green, blue);
            lastFogRed = red; lastFogGreen = green; lastFogBlue = blue;
        }
        if (uniformFogTreatment >= 0 && (desaturation != lastFogDesaturation || darkness != lastFogDarkness)) {
            GL20.glUniform2f(uniformFogTreatment, desaturation, darkness);
            lastFogDesaturation = desaturation; lastFogDarkness = darkness;
        }
    }

    private PostProcessDimensionSettings uploadedSettings;

    void uploadCelestialBackground(float red, float green, float blue) {
        if (uniformCelestialBackground < 0 || red == cachedCelestialBackgroundRed
                && green == cachedCelestialBackgroundGreen && blue == cachedCelestialBackgroundBlue) return;
        GL20.glUniform3f(uniformCelestialBackground, red, green, blue);
        cachedCelestialBackgroundRed = red;
        cachedCelestialBackgroundGreen = green;
        cachedCelestialBackgroundBlue = blue;
    }

    void uploadSettings(PostProcessDimensionSettings settings) {
        if (uploadedSettings == settings) return;
        if (uniformGradeAffine >= 0) GL20.glUniform4f(uniformGradeAffine,
                settings.gradeGain, settings.gradeBias, settings.gradeExponent, settings.gradeDeltaLn2);
        if (uniformGradeLinear >= 0) GL20.glUniform3f(uniformGradeLinear,
                settings.gradeLinearScale, settings.gradeLinearLuma, settings.gradeLinearBias);
        if (uniformGradeShadow >= 0) GL20.glUniform2f(uniformGradeShadow,
                settings.gradeShadowEdge, settings.gradeShadowInverseRange);
        if (uniformGradeShadowLuma >= 0) GL20.glUniform4f(uniformGradeShadowLuma,
                settings.gradeShadowLumaRed, settings.gradeShadowLumaGreen,
                settings.gradeShadowLumaBlue, settings.gradeShadowLumaOffset);
        if (uniformGammaPolynomial >= 0) GL20.glUniform3f(uniformGammaPolynomial,
                settings.gammaPolynomialX, settings.gammaPolynomialY, settings.gammaPolynomialZ);
        upload(uniformBloomLogStrength, settings.bloomLogStrength);
        upload(uniformSaturation, settings.uploadSaturation);
        upload(uniformVibrancy, settings.uploadVibrancy);
        upload(uniformLuminosity, settings.uploadLuminosity);
        upload(uniformRedMultiplier, settings.uploadRedMultiplier);
        upload(uniformGreenMultiplier, settings.uploadGreenMultiplier);
        upload(uniformBlueMultiplier, settings.uploadBlueMultiplier);
        upload(uniformColorGradeShadowProtection, settings.uploadColorGradeShadowProtection);
        upload(uniformBloomStrength, settings.uploadBloomStrength);
        upload(uniformBloomThreshold, settings.uploadBloomThreshold);
        upload(uniformBloomRadius, settings.uploadBloomRadius);
        upload(uniformCelestialBloomStrength, settings.uploadCelestialBloomStrength);
        upload(uniformCelestialBloomThreshold, settings.uploadCelestialBloomThreshold);
        upload(uniformCelestialBloomRadius, settings.uploadCelestialBloomRadius);
        uploadedSettings = settings;
    }

    private static void upload(int location, float value) {
        if (location >= 0) GL20.glUniform1f(location, value);
    }

    PostProcessProgram(int program, boolean triangle) {
        this(program, triangle, null);
    }

    PostProcessProgram(int program, boolean triangle, PostProcessDimensionSettings constantSettings) {
        this.id = program;
        this.triangle = triangle;
        this.constantSettings = constantSettings;

        uniformScene = GL20.glGetUniformLocation(program, "uScene");
        uniformCelestialSky = GL20.glGetUniformLocation(program, "uCelestialSky");
        uniformHandDepth = GL20.glGetUniformLocation(program, "uHandDepth");
        uniformDiffuseSky = GL20.glGetUniformLocation(program, "uDiffuseSky");
        uniformSourceFog = GL20.glGetUniformLocation(program, "uSourceFog");
        uniformFogTreatment = GL20.glGetUniformLocation(program, "uFogTreatment");
        uniformCelestialBackground = GL20.glGetUniformLocation(program, "uCelestialBackground");
        uniformCloudPlane = GL20.glGetUniformLocation(program, "uCloudPlane");
        uniformCloudBeforeDepth = GL20.glGetUniformLocation(program, "uCloudBeforeDepth");
        uniformCloudAfterDepth = GL20.glGetUniformLocation(program, "uCloudAfterDepth");
        uniformCloudStarsVisible = GL20.glGetUniformLocation(program, "uCloudStarsVisible");
        uniformBloomTexture = GL20.glGetUniformLocation(program, "uBloomTexture");
        uniformDepth = GL20.glGetUniformLocation(program, "uDepth");
        uniformNearPlane = GL20.glGetUniformLocation(program, "uNearPlane");
        uniformFarPlane = GL20.glGetUniformLocation(program, "uFarPlane");
        uniformProjectionScaleX = GL20.glGetUniformLocation(program, "uProjectionScaleX");
        uniformProjectionScaleY = GL20.glGetUniformLocation(program, "uProjectionScaleY");
        uniformProjectionOffsetX = GL20.glGetUniformLocation(program, "uProjectionOffsetX");
        uniformProjectionOffsetY = GL20.glGetUniformLocation(program, "uProjectionOffsetY");
        uniformProjectionValid = GL20.glGetUniformLocation(program, "uProjectionValid");
        uniformFogStart = GL20.glGetUniformLocation(program, "uFogStart");
        uniformFogEnd = GL20.glGetUniformLocation(program, "uFogEnd");
        uniformFogValid = GL20.glGetUniformLocation(program, "uFogValid");
        uniformFogDepthBounds = GL20.glGetUniformLocation(program, "uFogDepthBounds");
        uniformProjInv = GL20.glGetUniformLocation(program, "uProjInv");
        uniformMistFog = GL20.glGetUniformLocation(program, "uMistFog");
        uniformMistFogSquared = GL20.glGetUniformLocation(program, "uMistFogSquared");
        uniformMistBloomHaloFix = GL20.glGetUniformLocation(program, "uMistBloomHaloFix");
        uniformEntityBefore0 = GL20.glGetUniformLocation(program, "uEntityBefore0");
        uniformEntityAfter0 = GL20.glGetUniformLocation(program, "uEntityAfter0");
        uniformEntityBefore1 = GL20.glGetUniformLocation(program, "uEntityBefore1");
        uniformEntityAfter1 = GL20.glGetUniformLocation(program, "uEntityAfter1");
        uniformEntityMaskValid = GL20.glGetUniformLocation(program, "uEntityMaskValid");
        uniformEntityDepthCompact = GL20.glGetUniformLocation(program, "uEntityDepthCompact");
        uniformEntityMaskRendering = GL20.glGetUniformLocation(program, "uEntityMaskRendering");
        uniformTexelSize = GL20.glGetUniformLocation(program, "uTexelSize");
        uniformSceneTexelSize = GL20.glGetUniformLocation(program, "uSceneTexelSize");
        uniformGradeAffine = GL20.glGetUniformLocation(program, "uGradeAffine");
        uniformGradeLinear = GL20.glGetUniformLocation(program, "uGradeLinear");
        uniformGradeShadow = GL20.glGetUniformLocation(program, "uGradeShadow");
        uniformGradeShadowLuma = GL20.glGetUniformLocation(program, "uGradeShadowLuma");
        uniformGammaPolynomial = GL20.glGetUniformLocation(program, "uGammaPolynomial");
        uniformBloomLogStrength = GL20.glGetUniformLocation(program, "uBloomLogStrength");
        uniformSaturation = GL20.glGetUniformLocation(program, "uSaturation");
        uniformVibrancy = GL20.glGetUniformLocation(program, "uVibrancy");
        uniformLuminosity = GL20.glGetUniformLocation(program, "uLuminosity");
        uniformRedMultiplier = GL20.glGetUniformLocation(program, "uRedMultiplier");
        uniformGreenMultiplier = GL20.glGetUniformLocation(program, "uGreenMultiplier");
        uniformBlueMultiplier = GL20.glGetUniformLocation(program, "uBlueMultiplier");
        uniformColorGradeShadowProtection = GL20.glGetUniformLocation(program, "uColorGradeShadowProtection");
        uniformBloomStrength = GL20.glGetUniformLocation(program, "uBloomStrength");
        uniformBloomThreshold = GL20.glGetUniformLocation(program, "uBloomThreshold");
        uniformBloomRadius = GL20.glGetUniformLocation(program, "uBloomRadius");
        uniformCelestialBloomStrength = GL20.glGetUniformLocation(program, "uCelestialBloomStrength");
        uniformCelestialBloomThreshold = GL20.glGetUniformLocation(program, "uCelestialBloomThreshold");
        uniformCelestialBloomRadius = GL20.glGetUniformLocation(program, "uCelestialBloomRadius");
        uniformSkyStarBrightness = GL20.glGetUniformLocation(program, "uSkyStarBrightness");
        uniformSkyStarOnlyGate = GL20.glGetUniformLocation(program, "uSkyStarOnlyGate");
        uniformCelestialAtmosphereOnly = GL20.glGetUniformLocation(program, "uCelestialAtmosphereOnly");
        uniformCelestialFogMask = GL20.glGetUniformLocation(program, "uCelestialFogMask");
        uniformApplyColorGrade = GL20.glGetUniformLocation(program, "uApplyColorGrade");
        uniformApplyBloom = GL20.glGetUniformLocation(program, "uApplyBloom");
        uniformCelestialOnly = GL20.glGetUniformLocation(program, "uCelestialOnly");
        uniformUseBloomTexture = GL20.glGetUniformLocation(program, "uUseBloomTexture");
        uniformBloomPass = GL20.glGetUniformLocation(program, "uBloomPass");
        uniformFiveTapBloom = GL20.glGetUniformLocation(program, "uFiveTapBloom");
        uniformPixelCenterBloomPass = GL20.glGetUniformLocation(program, "uPixelCenterBloomPass");
        textureUnits = (uniformScene >= 0 ? 1 : 0)
                | (uniformBloomTexture >= 0 ? 2 : 0)
                | (uniformDepth >= 0 ? 4 : 0)
                | (uniformCelestialSky >= 0 || uniformHandDepth >= 0 ? 8 : 0)
                | (uniformCloudBeforeDepth >= 0 || uniformEntityBefore0 >= 0 ? 16 : 0)
                | (uniformCloudAfterDepth >= 0 || uniformEntityAfter0 >= 0 ? 32 : 0)
                | (uniformEntityBefore1 >= 0 || uniformDiffuseSky >= 0 ? 64 : 0)
                | (uniformEntityAfter1 >= 0 ? 128 : 0);
    }
}
