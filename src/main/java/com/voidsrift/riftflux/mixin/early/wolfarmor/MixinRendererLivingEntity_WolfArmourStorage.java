package com.voidsrift.riftflux.mixin.early.wolfarmor;

import com.attributestudios.wolfarmor.client.renderer.WolfArmorLayerRenderer;
import com.attributestudios.wolfarmor.entity.passive.WolfArmorCarrier;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityWolf;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RendererLivingEntity.class)
public abstract class MixinRendererLivingEntity_WolfArmourStorage {
    @Unique private float riftflux$wolfArmorPartialTicks;

    @Inject(
            method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V",
            at = @At("HEAD")
    )
    private void riftflux$captureWolfArmorPartialTicks(
            EntityLivingBase entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks,
            CallbackInfo ci
    ) {
        if (entity instanceof WolfArmorCarrier) {
            riftflux$wolfArmorPartialTicks = partialTicks;
        }
    }

    @Inject(
            method = "renderModel(Lnet/minecraft/entity/EntityLivingBase;FFFFFF)V",
            at = @At("RETURN")
    )
    private void riftflux$renderWolfArmorLayers(
            EntityLivingBase entity,
            float limbSwing,
            float limbSwingAmount,
            float ageInTicks,
            float netHeadYaw,
            float headPitch,
            float scale,
            CallbackInfo ci
    ) {
        if (entity instanceof EntityWolf && entity instanceof WolfArmorCarrier) {
            WolfArmorLayerRenderer.render(
                    (EntityWolf) entity,
                    limbSwing,
                    limbSwingAmount,
                    riftflux$wolfArmorPartialTicks,
                    ageInTicks,
                    netHeadYaw,
                    headPitch,
                    scale
            );
        }
    }
}
