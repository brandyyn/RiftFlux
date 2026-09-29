package com.voidsrift.riftflux.mixin.early.rtg;

import com.voidsrift.riftflux.diversity.RtgDiversityCompat;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.io.File;

/** Keeps RTG's structure toggles available to the optional provider bridge. */
@Mixin(targets = "rtg.config.rtg.ConfigRTG", remap = false)
@Pseudo
public abstract class MixinConfigRTG_DiversityFlags {
    @Shadow
    public static boolean generateVillages;

    @Shadow
    public static boolean generateScatteredFeatures;

    @Inject(method = "init", at = @At("TAIL"))
    private static void riftflux$captureStructureSettings(File configFile, CallbackInfo callbackInfo) {
        RtgDiversityCompat.captureStructureSettings(generateVillages, generateScatteredFeatures);
    }
}
