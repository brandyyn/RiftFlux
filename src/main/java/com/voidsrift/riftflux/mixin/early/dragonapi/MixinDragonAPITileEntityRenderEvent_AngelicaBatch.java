package com.voidsrift.riftflux.mixin.early.dragonapi;

import com.voidsrift.riftflux.client.AngelicaDragonApiBatchBridge;
import net.minecraft.client.renderer.tileentity.TileEntitySpecialRenderer;
import net.minecraft.tileentity.TileEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Restores Angelica's TesrBatchRenderer scope, TesrProviderDispatch, and BatchEligibility hooks
 * around TileEntitySpecialRenderer.renderTileEntityAt when DragonAPI's TILEENTITYRENDER ASM patch
 * redirects TileEntityRendererDispatcher through TileEntityRenderEvent.fire.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Instantiable.Event.Client.TileEntityRenderEvent", remap = false)
public abstract class MixinDragonAPITileEntityRenderEvent_AngelicaBatch {

    @Redirect(
            method = "fire(Lnet/minecraft/client/renderer/tileentity/TileEntitySpecialRenderer;Lnet/minecraft/tileentity/TileEntity;DDDF)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/tileentity/TileEntitySpecialRenderer;renderTileEntityAt(Lnet/minecraft/tileentity/TileEntity;DDDF)V",
                    remap = true
            ),
            require = 1
    )
    private static void riftflux$angelicaDispatchTesr(
            TileEntitySpecialRenderer tesr,
            TileEntity tileEntity,
            double x,
            double y,
            double z,
            float partialTicks
    ) {
        AngelicaDragonApiBatchBridge.renderTileEntity(tesr, tileEntity, x, y, z, partialTicks);
    }
}
