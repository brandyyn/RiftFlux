package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Virtual dispatch retains each renderer's scaling callback, including modded overrides. */
@Mixin(RendererLivingEntity.class)
public interface RendererLivingEntityCallbackInvoker {
    @Invoker("preRenderCallback")
    void riftflux$invokePreRenderCallback(EntityLivingBase entity, float partialTicks);
}
