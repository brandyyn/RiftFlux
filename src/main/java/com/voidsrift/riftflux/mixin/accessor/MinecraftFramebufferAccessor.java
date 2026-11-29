package com.voidsrift.riftflux.mixin.accessor;

import net.minecraft.client.Minecraft;
import net.minecraft.client.shader.Framebuffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Swaps the main framebuffer while the world renders at a reduced resolution (RenderResolution). */
@Mixin(Minecraft.class)
public interface MinecraftFramebufferAccessor {
    @Accessor("framebufferMc")
    void riftflux$setFramebufferMc(Framebuffer framebuffer);
}
