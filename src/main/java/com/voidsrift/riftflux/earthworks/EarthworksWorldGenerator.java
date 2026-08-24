package com.voidsrift.riftflux.earthworks;

import com.voidsrift.riftflux.ModConfig;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraft.world.gen.feature.WorldGenMinable;

public final class EarthworksWorldGenerator implements IWorldGenerator {
    @Override
    public void generate(
            Random random,
            int chunkX,
            int chunkZ,
            World world,
            IChunkProvider chunkGenerator,
            IChunkProvider chunkProvider
    ) {
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_chalk"),
                ModConfig.earthworksChalkSpawnRate,
                ModConfig.earthworksChalkMinSpawn,
                ModConfig.earthworksChalkMaxSpawn,
                ModConfig.earthworksChalkVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate_green"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
        generateVeins(
                random,
                chunkX,
                chunkZ,
                world,
                EarthworksContent.getBlock("block_slate_purple"),
                ModConfig.earthworksSlateSpawnRate,
                ModConfig.earthworksSlateMinSpawn,
                ModConfig.earthworksSlateMaxSpawn,
                ModConfig.earthworksSlateVeinSize
        );
    }

    private static void generateVeins(
            Random random,
            int chunkX,
            int chunkZ,
            World world,
            Block block,
            int attempts,
            int minimumY,
            int maximumY,
            int veinSize
    ) {
        WorldGenMinable generator = new WorldGenMinable(block, veinSize);
        for (int i = 0; i < attempts; i++) {
            int x = chunkX * 16 + random.nextInt(16);
            int y = random.nextInt(maximumY - minimumY) + minimumY;
            int z = chunkZ * 16 + random.nextInt(16);
            generator.generate(world, random, x, y, z);
        }
    }
}
