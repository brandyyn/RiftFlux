package com.voidsrift.riftflux.mixin.early.particles;

import net.minecraft.client.multiplayer.WorldClient;
import net.minecraft.client.particle.EntityFX;
import net.minecraft.entity.Entity;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(World.class)
public abstract class MixinWorld_EmptyParticleSections {
    // This predicate gates only vanilla's block column. The subsequent entity query still runs.
    @Redirect(method = "getCollidingBoundingBoxes", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/World;blockExists(III)Z"), require = 1)
    private boolean riftflux$scanParticleColumn(World world, int x, int y, int z, Entity mover, AxisAlignedBB box) {
        if (!world.blockExists(x, y, z)) return false;
        if (!(mover instanceof EntityFX) || world.getClass() != WorldClient.class) return true;
        // Vanilla substitutes solid blocks outside the world border and includes one row below
        // the sweep for tall shapes such as fences. Leave nonstandard heights to the original loop.
        if (x < -30000000 || x >= 30000000 || z < -30000000 || z >= 30000000) return true;
        int low = MathHelper.floor_double(box.minY) - 1;
        int high = MathHelper.floor_double(box.maxY + 1.0D) - 1;
        if (low < 0 || high >= 256 || high < low) return true;
        Chunk chunk = world.getChunkFromBlockCoords(x, z);
        if (chunk.getClass() != Chunk.class) return true;
        ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
        if ((high >> 4) >= sections.length) return true;
        for (int i = low >> 4; i <= (high >> 4); i++) {
            ExtendedBlockStorage section = sections[i];
            // Supernova keeps light-only sections nonempty for packet transport. Only blocks collide.
            if (section != null && ((ParticleSectionAccessor) section).riftflux$occupiedBlocks() != 0) return true;
        }
        return false;
    }
}
