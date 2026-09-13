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
 * First-person SkinPort arms are rendered through RenderPlayer's direct arm
 * entry point, not SkinPortModelPlayer.func_78088_a. Keep the backface render
 * window active around that path as well, so its sleeve child ModelRenderer
 * gets the same treatment as the normal full-body path.
 */
@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortRenderPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortRenderPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortRenderPlayer_Backfaces {
    @Unique
    private boolean riftflux$skinPortRenderActive;

    @Inject(method = "func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("HEAD"))
    private void riftflux$beginSkinPortFirstPersonArmRender(
            net.minecraft.entity.player.EntityPlayer player,
            CallbackInfo ci
    ) {
        if (!ModConfig.skinPortRenderArmBackfaces) {
            return;
        }

        SkinPortBackfaceRenderState.begin();
        this.riftflux$skinPortRenderActive = true;
    }

    @Inject(method = "func_82441_a(Lnet/minecraft/entity/player/EntityPlayer;)V", at = @At("RETURN"))
    private void riftflux$endSkinPortFirstPersonArmRender(
            net.minecraft.entity.player.EntityPlayer player,
            CallbackInfo ci
    ) {
        if (this.riftflux$skinPortRenderActive) {
            SkinPortBackfaceRenderState.end();
            this.riftflux$skinPortRenderActive = false;
        }
    }
}
