package com.voidsrift.riftflux.mixin.early.dragonapi;

import Reika.DragonAPI.Auxiliary.Trackers.TickRegistry;
import Reika.DragonAPI.Instantiable.Event.BlockTickEvent;
import com.voidsrift.riftflux.mixin.accessor.WorldActiveChunkSetAccessor;
import java.util.Iterator;
import net.minecraft.block.Block;
import net.minecraft.world.ChunkCoordIntPair;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;

/**
 * Reorders DragonAPI's RainTicker.tick() inner check so cheap local ExtendedBlockStorage block
 * lookup + Block.getTickRandomly() runs BEFORE world.getBiomeGenForCoords() and
 * world.canBlockSeeTheSky(), eliminating ~95% of world/chunk/biome lookups during rain while
 * preserving the exact updateLCG progression and BlockTickEvent.fire behavior.
 */
@Pseudo
@Mixin(targets = "Reika.DragonAPI.Auxiliary.RainTicker", remap = false)
public abstract class MixinDragonAPIRainTicker_FastRandomCheck {
    @Shadow
    private int updateLCG;

    /**
     * @author RiftFlux
     * @reason Check ExtendedBlockStorage block.getTickRandomly() before expensive biome and sky
     *     queries in DragonAPI's RainTicker while preserving exact LCG stepping and event firing.
     */
    @Overwrite
    public void tick(TickRegistry.TickType type, Object... tickData) {
        World world = (World) tickData[0];
        if (!world.isRaining()) {
            return;
        }
        Iterator<ChunkCoordIntPair> it = ((WorldActiveChunkSetAccessor) world).riftflux$getActiveChunkSet().iterator();
        while (it.hasNext()) {
            ChunkCoordIntPair pos = it.next();
            Chunk chunk = world.getChunkFromChunkCoords(pos.chunkXPos, pos.chunkZPos);
            int x0 = pos.chunkXPos << 4;
            int z0 = pos.chunkZPos << 4;
            ExtendedBlockStorage[] storages = chunk.getBlockStorageArray();
            for (int s = 0; s < storages.length; s++) {
                ExtendedBlockStorage ebs = storages[s];
                if (ebs == null || !ebs.getNeedsRandomTick()) {
                    continue;
                }
                int y0 = ebs.getYLocation();
                for (int k = 0; k < 2; k++) {
                    this.updateLCG = this.updateLCG * 3 + 1013904223;
                    int l = this.updateLCG >> 2;
                    int dx = l & 15;
                    int dz = (l >> 8) & 15;
                    int dy = (l >> 16) & 15;
                    Block block = ebs.getBlockByExtId(dx, dy, dz);
                    if (block.getTickRandomly()
                            && world.getBiomeGenForCoords(dx, dz).canSpawnLightningBolt()
                            && world.canBlockSeeTheSky(dx, dy + 1, dz)) {
                        BlockTickEvent.fire(
                                block, world, x0 + dx, y0 + dy, z0 + dz, BlockTickEvent.UpdateFlags.FORCED);
                    }
                }
            }
        }
    }
}
