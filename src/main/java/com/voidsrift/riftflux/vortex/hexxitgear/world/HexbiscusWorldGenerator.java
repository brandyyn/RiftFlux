package com.voidsrift.riftflux.vortex.hexxitgear.world;

import com.voidsrift.riftflux.vortex.hexxitgear.HexxitGearContent;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.WorldType;
import net.minecraft.world.chunk.IChunkProvider;

import java.util.Random;

public final class HexbiscusWorldGenerator implements IWorldGenerator {
    private final IntOpenHashSet dimensionBlacklist;

    public HexbiscusWorldGenerator(int[] dimensionBlacklist) {
        this.dimensionBlacklist = dimensionBlacklist == null
                ? new IntOpenHashSet()
                : new IntOpenHashSet(dimensionBlacklist);
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world,
                         IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (dimensionBlacklist.contains(world.provider.dimensionId)
                || world.getWorldInfo().getTerrainType() == WorldType.FLAT) {
            return;
        }

        int startX = (chunkX << 4) + random.nextInt(16);
        int startZ = (chunkZ << 4) + random.nextInt(16);
        int tries = random.nextInt(2);
        for (int i = 0; i < tries; ++i) {
            int x = startX + random.nextInt(8) - random.nextInt(8);
            int z = startZ + random.nextInt(8) - random.nextInt(8);
            int y = world.getHeightValue(x, z);
            boolean clear = world.isAirBlock(x, y, z) || world.getBlock(x, y, z) == Blocks.snow;
            if (clear
                    && HexxitGearContent.hexbiscus.canPlaceBlockAt(world, x, y, z)
                    && random.nextInt(50) <= 1) {
                world.setBlock(x, y, z, HexxitGearContent.hexbiscus, 0, 2);
            }
        }
    }
}
