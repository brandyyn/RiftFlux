/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.IWorldGenerator
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.IChunkProvider
 *  net.minecraftforge.common.util.ForgeDirection
 */
package net.nmccoy.legendgear;

import com.voidsrift.riftflux.ModConfig;
import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.util.ForgeDirection;
import net.nmccoy.legendgear.LegendGear2;
import net.nmccoy.legendgear.block.AzuriteOreBlock;

public class AzuriteGenerator
implements IWorldGenerator {
    public static final int attempts = 1;
    public static final int minAltitude = 100;
    public static final int maxAltitude = 110;
    public static final float density = 0.5f;
    private static final int SAFE_CHUNK_BORDER = 2;
    private static final int SAFE_CHUNK_SPAN = 16 - SAFE_CHUNK_BORDER * 2;

    private boolean canBlockBreathe(World world, int x, int y, int z) {
        if (world.isAirBlock(x + 1, y, z)) {
            return true;
        }
        if (world.isAirBlock(x - 1, y, z)) {
            return true;
        }
        if (world.isAirBlock(x, y + 1, z)) {
            return true;
        }
        if (world.isAirBlock(x, y - 1, z)) {
            return true;
        }
        if (world.isAirBlock(x, y, z + 1)) {
            return true;
        }
        return world.isAirBlock(x, y, z - 1);
    }

    private void generateOres(Random random, World world, int coreX, int coreY, int coreZ, ForgeDirection airDirection) {
        int y;
        AzuriteOreBlock azurineOre = LegendGear2.azuriteOreBlock;
        Block azurineCrystal = Blocks.air;
        int r = 2;
        int h = 2;
        if (airDirection == ForgeDirection.EAST || airDirection == ForgeDirection.WEST) {
            int x = coreX;
            for (y = coreY - h; y <= coreY + h; ++y) {
                for (int z = coreZ - r; z <= coreZ + r; ++z) {
                    if (!(random.nextFloat() < 0.5f) || world.getBlock(x, y, z) != Blocks.stone || !world.isAirBlock(x + airDirection.offsetX, y, z) || !isBiomeAllowed(world, x, z)) continue;
                    world.setBlock(x, y, z, (Block)azurineOre, 0, 2);
                    world.setBlock(x + airDirection.offsetX, y, z, azurineCrystal, 0, 2);
                }
            }
        }
        if (airDirection == ForgeDirection.NORTH || airDirection == ForgeDirection.SOUTH) {
            int z = coreZ;
            for (y = coreY - h; y <= coreY + h; ++y) {
                for (int x = coreX - r; x <= coreX + r; ++x) {
                    if (!(random.nextFloat() < 0.5f) || world.getBlock(x, y, z) != Blocks.stone || !world.isAirBlock(x, y, z + airDirection.offsetZ) || !isBiomeAllowed(world, x, z)) continue;
                    world.setBlock(x, y, z, (Block)azurineOre, 0, 2);
                    world.setBlock(x, y, z + airDirection.offsetZ, azurineCrystal, 0, 2);
                }
            }
        }
    }

    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (world == null || world.provider == null || LegendGear2.azuriteOreBlock == null) {
            return;
        }
        if (world.provider.dimensionId == 0) {
            // 60 probe reads, all inside this chunk: one chunk lookup instead of one per block.
            com.voidsrift.riftflux.util.ChunkBlockReader reader = new com.voidsrift.riftflux.util.ChunkBlockReader(world);
            for (int i = 0; i < 1; ++i) {
                Block b;
                Block a;
                int z;
                int x;
                int localZ;
                int y = random.nextInt(11) + 100;
                // Ore/crystal strips extend two blocks sideways and one block
                // toward the exposed face.  Keep their complete footprint in
                // the generating chunk to avoid cascading neighbor loads.
                int localX = random.nextInt(SAFE_CHUNK_SPAN) + SAFE_CHUNK_BORDER;
                // z + 1 is sampled below; omit the final local row so it
                // cannot touch the next chunk.
                for (localZ = 0; localZ < 15; ++localZ) {
                    x = localX + chunkX * 16;
                    z = localZ + chunkZ * 16;
                    a = reader.get(x, y, z);
                    b = reader.get(x, y, z + 1);
                    if (a == Blocks.stone && b == Blocks.air) {
                        this.generateOres(random, world, x, y, z, ForgeDirection.SOUTH);
                    }
                    if (a != Blocks.air || b != Blocks.stone) continue;
                    this.generateOres(random, world, x, y, z + 1, ForgeDirection.NORTH);
                }
                localZ = random.nextInt(SAFE_CHUNK_SPAN) + SAFE_CHUNK_BORDER;
                // Likewise, the east-facing probe reads x + 1.
                for (localX = 0; localX < 15; ++localX) {
                    x = localX + chunkX * 16;
                    z = localZ + chunkZ * 16;
                    a = reader.get(x, y, z);
                    b = reader.get(x + 1, y, z);
                    if (a == Blocks.stone && b == Blocks.air) {
                        this.generateOres(random, world, x, y, z, ForgeDirection.EAST);
                    }
                    if (a != Blocks.air || b != Blocks.stone) continue;
                    this.generateOres(random, world, x + 1, y, z, ForgeDirection.WEST);
                }
            }
        }
    }

    private static boolean isBiomeAllowed(World world, int x, int z) {
        BiomeGenBase biome = world.getBiomeGenForCoords(x, z);
        if (matchesAnyBiome(biome, ModConfig.legendGearAzuriteBiomeBlacklist)) {
            return false;
        }
        String[] whitelist = ModConfig.legendGearAzuriteBiomeWhitelist;
        return whitelist == null || whitelist.length == 0 || matchesAnyBiome(biome, whitelist);
    }

    private static boolean matchesAnyBiome(BiomeGenBase biome, String[] entries) {
        if (biome == null || entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                return true;
            }
        }
        return false;
    }
}
