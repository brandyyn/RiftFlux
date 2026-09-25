package com.voidsrift.riftflux.mixin.early.locallooks;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.locallooks.LocalLooksPlayerData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = {
        "lain.mods.skinport.impl.forge.SkinPortModelPlayer",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_MPM",
        "lain.mods.skinport.impl.forge.compat.SkinPortModelPlayer_RPA"
}, remap = false)
@Pseudo
public abstract class MixinSkinPortModelPlayer_LocalLooks {
    @Shadow(remap = false)
    public boolean smallArms;

    @Inject(method = "func_78088_a(Lnet/minecraft/entity/Entity;FFFFFF)V", at = @At("HEAD"))
    private void riftflux$applyLocalLooksArms(
            net.minecraft.entity.Entity entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo callback
    ) {
        if (!ModConfig.enableLocalLooksModule || !(entity instanceof net.minecraft.entity.player.EntityPlayer)) {
            return;
        }
        LocalLooksPlayerData data = LocalLooksPlayerData.get((net.minecraft.entity.player.EntityPlayer) entity);
        if (data != null && data.hasCustomSkin()) {
            this.smallArms = data.hasSlimArms();
        }
    }
}
