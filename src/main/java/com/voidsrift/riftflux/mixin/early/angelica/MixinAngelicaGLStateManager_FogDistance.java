package com.voidsrift.riftflux.mixin.early.angelica;

import com.gtnewhorizons.angelica.glsm.stacks.FogStateStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps Angelica's generated fixed-function shaders in sync with NV radial fog. */
@Pseudo
@Mixin(targets = "com.gtnewhorizons.angelica.glsm.GLStateManager", remap = false)
public abstract class MixinAngelicaGLStateManager_FogDistance {
    private static final int GL_FOG_DISTANCE_MODE_NV = 34138;
    private static final int GL_EYE_RADIAL_NV = 34139;
    private static final int GL_EYE_PLANE_NV = 34140;
    private static final int GL_EYE_PLANE_ABSOLUTE_NV = 34141;

    @Shadow
    public static FogStateStack getFogState() {
        throw new AssertionError();
    }

    @Inject(method = "glFogi(II)V", at = @At("TAIL"))
    private static void riftflux$trackFogDistanceMode(int pname, int param, CallbackInfo ci) {
        if (pname != GL_FOG_DISTANCE_MODE_NV) {
            return;
        }

        int mode;
        if (param == GL_EYE_RADIAL_NV) {
            mode = 0;
        } else if (param == GL_EYE_PLANE_NV) {
            mode = 1;
        } else if (param == GL_EYE_PLANE_ABSOLUTE_NV) {
            mode = 2;
        } else {
            return;
        }
        getFogState().setFogDistanceMode(mode);
    }
}
