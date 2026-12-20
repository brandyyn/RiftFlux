package com.voidsrift.riftflux.mixin.late.automagy;

import net.minecraft.client.renderer.RenderBlocks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Reuses a single RenderBlocks instance in Automagy's BlockJarXPRenderer.renderLiquid
 * instead of allocating a new RenderBlocks (and its internal float arrays) on every XP jar
 * TESR render every frame.
 */
@Pseudo
@Mixin(targets = "tuhljin.automagy.renderers.BlockJarXPRenderer", remap = false)
public abstract class MixinAutomagyJarXPRenderer_ReuseRenderBlocks {
    @Unique
    private final RenderBlocks riftflux$sharedRenderBlocks = new RenderBlocks();

    @Redirect(
            method = "renderLiquid",
            at = @At(
                    value = "NEW",
                    target = "()Lnet/minecraft/client/renderer/RenderBlocks;"
            ),
            require = 1
    )
    private RenderBlocks riftflux$reuseRenderBlocks() {
        return this.riftflux$sharedRenderBlocks;
    }
}
