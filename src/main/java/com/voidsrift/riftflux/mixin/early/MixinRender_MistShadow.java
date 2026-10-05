package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/** Skip the ground-shadow branch before its distance checks and geometry work. */
@Mixin(Render.class)
public abstract class MixinRender_MistShadow {
    @Shadow protected float shadowSize;

    @Redirect(method = "doRenderShadowAndFire", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/renderer/entity/Render;shadowSize:F", opcode = 180))
    private float riftflux$skipDisabledShadow(Render renderer, Entity entity, double x, double y, double z,
            float yaw, float partialTicks) {
        // A zero size bypasses the entire shadow branch. The independent fire
        // branch below it still runs, and enabled shadows retain vanilla handling.
        boolean disabled = entity instanceof EntityItem ? ModConfig.disableItemShadows : ModConfig.disableEntityShadows;
        return disabled ? 0.0F : this.shadowSize;
    }
}
