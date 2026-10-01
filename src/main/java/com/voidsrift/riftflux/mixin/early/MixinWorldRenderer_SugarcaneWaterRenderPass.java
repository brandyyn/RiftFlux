package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.legendgear.client.StarryOverlayRenderer;
import gravestone.block.BlockGSGraveStone;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.WorldRenderer;
import net.minecraft.init.Blocks;
import net.minecraft.world.ChunkCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import tk.nukeduck.hearts.block.BlockHeartCrystal;

@Mixin(WorldRenderer.class)
public abstract class MixinWorldRenderer_SugarcaneWaterRenderPass {
    @Unique
    private boolean riftflux$appliedWorldOverlay;

    @Redirect(
            method = "updateRenderer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/ChunkCache;getBlock(III)Lnet/minecraft/block/Block;"
            ),
            require = 0
    )
    private Block riftflux$captureOverlayCoordinates(ChunkCache cache, int x, int y, int z) {
        this.riftflux$appliedWorldOverlay = StarryOverlayRenderer.hasAppliedSparkleOverlay(cache, x, y, z);
        return cache.getBlock(x, y, z);
    }

    @Redirect(
            method = "updateRenderer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;getRenderBlockPass()I"
            ),
            require = 0
    )
    private int riftflux$getSugarcaneRenderBlockPass(Block block) {
        if (this.riftflux$appliedWorldOverlay || riftflux$usesWaterRenderPass(block)) {
            return 1;
        }
        return block.getRenderBlockPass();
    }

    @Redirect(
            method = "updateRenderer",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/block/Block;canRenderInPass(I)Z",
                    remap = false
            ),
            require = 0
    )
    private boolean riftflux$canRenderSugarcaneInWaterPass(Block block, int pass) {
        boolean nativePass = riftflux$usesWaterRenderPass(block)
                ? pass == 0 || pass == 1
                : block.canRenderInPass(pass);
        boolean forcedOverlayPass = this.riftflux$appliedWorldOverlay && pass == 1 && !nativePass;
        StarryOverlayRenderer.setForcedWorldOverlayPass(forcedOverlayPass, pass);
        return nativePass || this.riftflux$appliedWorldOverlay && pass == 1;
    }

    // DragonAPI replaces both vanilla pass calls before mixins apply. Preserve
    // its event results, then add the infused block's translucent overlay pass.
    @Redirect(
            method = "updateRenderer",
            at = @At(value = "INVOKE", target = "LReika/DragonAPI/Instantiable/Event/Client/RenderBlockAtPosEvent;getMaxRenderPass(Lnet/minecraft/block/Block;III)I", remap = false),
            require = 0
    )
    private int riftflux$getDragonApiOverlayMaxPass(Block block, int x, int y, int z) {
        int maxPass = Reika.DragonAPI.Instantiable.Event.Client.RenderBlockAtPosEvent.getMaxRenderPass(block, x, y, z);
        return this.riftflux$appliedWorldOverlay || riftflux$usesWaterRenderPass(block)
                ? Math.max(1, maxPass) : maxPass;
    }

    @Redirect(
            method = "updateRenderer",
            at = @At(value = "INVOKE", target = "LReika/DragonAPI/Instantiable/Event/Client/RenderBlockAtPosEvent;checkCanRenderPass(Lnet/minecraft/block/Block;IIII)Z", remap = false),
            require = 0
    )
    private boolean riftflux$checkDragonApiOverlayPass(Block block, int pass, int x, int y, int z) {
        boolean nativePass = Reika.DragonAPI.Instantiable.Event.Client.RenderBlockAtPosEvent.checkCanRenderPass(block, pass, x, y, z);
        boolean waterPass = riftflux$usesWaterRenderPass(block) && (pass == 0 || pass == 1);
        boolean overlayPass = this.riftflux$appliedWorldOverlay && pass == 1;
        StarryOverlayRenderer.setForcedWorldOverlayPass(overlayPass && !nativePass && !waterPass, pass);
        return nativePass || waterPass || overlayPass;
    }

    private static boolean riftflux$usesWaterRenderPass(Block block) {
        return ModConfig.allowSugarcaneInWater && block == Blocks.reeds
                || ModConfig.enableGravestoneModule
                && ModConfig.waterlogGravestones
                && block instanceof BlockGSGraveStone
                || ModConfig.enableHeartCrystalModule
                && ModConfig.waterlogHeartCrystals
                && block instanceof BlockHeartCrystal;
    }
}
