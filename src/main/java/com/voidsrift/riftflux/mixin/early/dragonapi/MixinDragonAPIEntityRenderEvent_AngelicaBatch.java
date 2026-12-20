package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.voidsrift.riftflux.client.AngelicaDragonApiBatchBridge;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores Angelica's BatchEligibility and EntityShadowReplay hooks around Render.doRender
 * when DragonAPI's ENTITYRENDER ASM patch redirects RenderManager through EntityRenderEvent.fire.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.Client.EntityRenderEvent", remap = false)
public abstract class MixinDragonAPIEntityRenderEvent_AngelicaBatch {

    @Redirect(
            method = "fire(Lnet/minecraft/client/renderer/entity/Render;Lnet/minecraft/entity/Entity;DDDFF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/Render;doRender(Lnet/minecraft/entity/Entity;DDDFF)V",
                    remap = true
            ),
            require = 1
    )
    private static void riftflux$angelicaObserveDoRender(
            Render render,
            Entity entity,
            double x,
            double y,
            double z,
            float yaw,
            float partialTicks
    ) {
        AngelicaDragonApiBatchBridge.renderEntity(render, entity, x, y, z, yaw, partialTicks);
    }
}
