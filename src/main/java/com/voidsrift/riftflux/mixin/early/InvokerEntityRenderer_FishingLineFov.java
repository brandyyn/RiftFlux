package com.voidsrift.riftflux.mixin.early;

import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Exposes the world and first-person hand FOVs to the fishing line renderer. */
@Mixin(EntityRenderer.class)
public interface InvokerEntityRenderer_FishingLineFov {
    @Invoker("getFOVModifier")
    float riftflux$getFOVModifier(float partialTicks, boolean useFovSetting);
}
