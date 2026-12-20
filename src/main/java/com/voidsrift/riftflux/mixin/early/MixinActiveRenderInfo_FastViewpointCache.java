package com.voidsrift.riftflux.mixin.early;

import com.voidsrift.riftflux.client.ActiveRenderInfoViewpointCache;
import net.minecraft.block.Block;
import net.minecraft.client.renderer.ActiveRenderInfo;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Reuses the per-frame viewpoint block lookup in ActiveRenderInfo.getBlockAtEntityViewpoint
 * across repeated fog/sky/mist queries within the same renderWorld pass, eliminating repeated
 * Vec3/ChunkPosition allocations and chunk block lookups.
 */
@Mixin(ActiveRenderInfo.class)
public abstract class MixinActiveRenderInfo_FastViewpointCache {

    @Inject(
            method = "getBlockAtEntityViewpoint(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;F)Lnet/minecraft/block/Block;",
            at = @At("HEAD"),
            cancellable = true,
            require = 1
    )
    private static void riftflux$getCachedViewpointBlock(
            World world, EntityLivingBase entity, float partialTicks, CallbackInfoReturnable<Block> cir) {
        if (ActiveRenderInfoViewpointCache.matches(world, entity, partialTicks)) {
            cir.setReturnValue(ActiveRenderInfoViewpointCache.getCachedBlock());
        }
    }

    @Inject(
            method = "getBlockAtEntityViewpoint(Lnet/minecraft/world/World;Lnet/minecraft/entity/EntityLivingBase;F)Lnet/minecraft/block/Block;",
            at = @At("RETURN"),
            require = 1
    )
    private static void riftflux$storeCachedViewpointBlock(
            World world, EntityLivingBase entity, float partialTicks, CallbackInfoReturnable<Block> cir) {
        ActiveRenderInfoViewpointCache.store(world, entity, partialTicks, cir.getReturnValue());
    }
}
