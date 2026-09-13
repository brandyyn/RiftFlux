package com.voidsrift.riftflux.mixin.early.skinport;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.client.skinport.SkinPortBackfaceRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * SkinPort's 1.7.10 arm-layer boxes have all six quads, but shader/render
 * setups that enable face culling can discard the inward-wound hand quads.
 * Modern player layers render those quads from either winding direction.
 */
@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortModelPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortModelPlayer_Backfaces {
    @Unique
    private boolean riftflux$skinPortRenderActive;

    @Inject(method = "func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("HEAD"))
    private void riftflux$beginSkinPortArmLayerRender(
            net.minecraft.entity.Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo ci
    ) {
        if (!ModConfig.skinPortRenderArmBackfaces) {
            return;
        }

        SkinPortBackfaceRenderState.begin();
        this.riftflux$skinPortRenderActive = true;
    }

    @Inject(method = "func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("RETURN"))
    private void riftflux$endSkinPortArmLayerRender(
            net.minecraft.entity.Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo ci
    ) {
        if (this.riftflux$skinPortRenderActive) {
            SkinPortBackfaceRenderState.end();
            this.riftflux$skinPortRenderActive = false;
        }
    }
}
