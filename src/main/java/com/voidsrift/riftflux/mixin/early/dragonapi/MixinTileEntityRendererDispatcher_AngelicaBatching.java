package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.gtnewhorizons.angelica.config.AngelicaConfig;
import com.gtnewhorizons.angelica.mixins.interfaces.IBatchEligibility;
import com.gtnewhorizons.angelica.rendering.tesr.BatchEligibility;
import com.gtnewhorizons.angelica.rendering.tesr.TesrBatchRenderer;
import com.voidsrift.riftflux.client.AngelicaDragonApiBatchBridge;
import com.voidsrift.riftflux.compat.angelica.AngelicaTesrScopes;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.renderer.tileentity.TileEntityRendererDispatcher;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** DragonAPI replaces the virtual draw call that Angelica's ordinary redirect observes. */
@Mixin(TileEntityRendererDispatcher.class)
public abstract class MixinTileEntityRendererDispatcher_AngelicaBatching {
    @WrapOperation(method = "renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDF)V",
            at = @At(value = "INVOKE", target = "LReika/DragonAPI/Instantiable/Event/Client/TileEntityRenderEvent;fire(Lnet/minecraft/client/renderer/tileentity/TileEntitySpecialRenderer;Lnet/minecraft/tileentity/TileEntity;DDDF)V",
                    remap = false), require = 0)
    private void riftflux$observeDragonApiTesr(TileEntitySpecialRenderer renderer, TileEntity tile,
            double x, double y, double z, float partialTicks, Operation<Void> original) {
        AngelicaTesrScopes.begin(TesrBatchRenderer.INSTANCE);
        try {
            if (!AngelicaConfig.enableEntityBatching) {
                original.call(renderer, tile, x, y, z, partialTicks);
                return;
            }
            IBatchEligibility holder = (IBatchEligibility) renderer;
            byte state = holder.angelica$batchState();
            BatchEligibility.begin(state, AngelicaDragonApiBatchBridge.drawCalls());
            try {
                // Keep event listeners, cancellation and the original renderer together.
                // A provider shortcut here would bypass DragonAPI's callbacks.
                original.call(renderer, tile, x, y, z, partialTicks);
            } finally {
                byte next = BatchEligibility.end(state, AngelicaDragonApiBatchBridge.drawCalls());
                if (next != state) {
                    holder.angelica$setBatchState(next);
                    BatchEligibility.onStateChange(renderer, next);
                }
            }
        } finally {
            AngelicaTesrScopes.end(TesrBatchRenderer.INSTANCE);
        }
    }
}
