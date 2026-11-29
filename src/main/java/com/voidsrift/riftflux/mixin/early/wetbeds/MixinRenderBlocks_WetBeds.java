package com.voidsrift.riftflux.mixin.early.wetbeds;

import com.voidsrift.riftflux.wetbeds.client.WetBedsClient;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.RenderBlocks;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.world.IBlockAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Wet beds look darker: the six face colours of {@code renderBlockBed} are scaled. The shade lives on the RenderBlocks
 * instance, so each chunk-building thread (Angelica uses one RenderBlocks per worker) keeps its own. Loaded only when
 * Wet Beds and its darkening are enabled.
 */
@Mixin(RenderBlocks.class)
public abstract class MixinRenderBlocks_WetBeds {
    @Shadow
    public IBlockAccess blockAccess;

    @Unique
    private float riftflux$bedShade = 1.0F;

    @Inject(method = "renderBlockBed", at = @At("HEAD"))
    private void riftflux$resolveBedShade(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
        riftflux$bedShade = WetBedsClient.shade(this.blockAccess, x, y, z);
    }

    @Redirect(method = "renderBlockBed", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/Tessellator;setColorOpaque_F(FFF)V"))
    private void riftflux$shadeBedFace(Tessellator tessellator, float red, float green, float blue) {
        float shade = riftflux$bedShade;
        tessellator.setColorOpaque_F(red * shade, green * shade, blue * shade);
    }
}
