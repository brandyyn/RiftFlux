/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  cpw.mods.fml.common.IWorldGenerator
 *  net.minecraft.block.Block
 *  net.minecraft.init.Blocks
 *  net.minecraft.world.IBlockAccess
 *  net.minecraft.world.World
 *  net.minecraft.world.chunk.IChunkProvider
 */
package net.nmccoy.legendgear;

import com.voidsrift.riftflux.util.ConfigResolver;
import cpw.mods.fml.common.IWorldGenerator;
import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;
import net.minecraft.world.biome.BiomeGenBase;
import net.minecraft.world.chunk.IChunkProvider;
import net.nmccoy.legendgear.LegendGear2;

public class StarwellGenerator
implements IWorldGenerator {
    public static final int GENERATION_PRIORITY = Integer.MAX_VALUE;
    static final int INV_CHANCE = 40;
    public static ArrayList<Block> replaceable_ground;
    private final IntSet biomeWhitelist;
    private final IntSet biomeBlacklist;
    private final boolean hasBiomeWhitelist;

    public StarwellGenerator() {
        replaceable_ground = new ArrayList();
        replaceable_ground.add((Block)Blocks.grass);
        replaceable_ground.add(Blocks.dirt);
        replaceable_ground.add((Block)Blocks.sand);
        replaceable_ground.add(Blocks.gravel);
        replaceable_ground.add((Block)Blocks.mycelium);
        replaceable_ground.add(Blocks.stone);
        this.biomeWhitelist = resolveBiomeIds(LegendGear2.CONFIG_STARWELL_BIOME_WHITELIST);
        this.biomeBlacklist = resolveBiomeIds(LegendGear2.CONFIG_STARWELL_BIOME_BLACKLIST);
        this.hasBiomeWhitelist = hasEntries(LegendGear2.CONFIG_STARWELL_BIOME_WHITELIST);
    }

    private boolean suitableSurface(World world, int x, int y, int z) {
        boolean ok = true;
        for (int i = 0; i < 9; ++i) {
            Block ground;
            int dx = i % 3 - 1;
            int dz = i / 3 - 1;
            if (world.getPrecipitationHeight(x + dx, z + dz) != y) {
                ok = false;
            }
            if (!world.getBlock(x + dx, y, z + dz).isReplaceable((IBlockAccess)world, x + dx, y, z + dz)) {
                ok = false;
            }
            if (!replaceable_ground.contains(ground = world.getBlock(x + dx, y - 1, z + dz))) {
                ok = false;
            }
            if (!ok) break;
        }
        return ok;
    }

    public void buildWell(World world, int x, int y, int z) {
        for (int i = 0; i < 9; ++i) {
            int dx = i % 3 - 1;
            int dz = i / 3 - 1;
            if (dx != 0 || dz != 0) {
                world.setBlock(x + dx, y - 1, z + dz, (Block)LegendGear2.starwellFrameBlock, 0, 2);
            }
            world.setBlock(x + dx, y, z + dz, Blocks.air, 0, 2);
        }
        world.setBlock(x, y - 1, z, Blocks.air, 0, 2);
        world.setBlock(x - 1, y - 2, z, (Block)LegendGear2.starwellFrameBlock, 0, 2);
        world.setBlock(x + 1, y - 2, z, (Block)LegendGear2.starwellFrameBlock, 0, 2);
        world.setBlock(x, y - 2, z - 1, (Block)LegendGear2.starwellFrameBlock, 0, 2);
        world.setBlock(x, y - 2, z + 1, (Block)LegendGear2.starwellFrameBlock, 0, 2);
        world.setBlock(x, y - 2, z, (Block)LegendGear2.starwellBlock, 1, 2);
    }

    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator, IChunkProvider chunkProvider) {
        if (random.nextInt(Math.max(1, LegendGear2.CONFIG_STARWELL_GENERATION_RARITY)) != 0) {
            return;
        }
        int maxBuildY = Math.max(2, world.getActualHeight() - 1);
        int minY = Math.max(2, Math.min(maxBuildY, LegendGear2.CONFIG_STARWELL_MIN_Y));
        int maxY = Math.max(2, Math.min(maxBuildY, LegendGear2.CONFIG_STARWELL_MAX_Y));
        if (maxY < minY) {
            int swap = minY;
            minY = maxY;
            maxY = swap;
        }
        int tx = 0;
        int ty = 0;
        int tz = 0;
        boolean success = false;
        for (int attempt = 0; attempt < LegendGear2.CONFIG_MAX_STARWELL_ATTEMPTS && !success; ++attempt) {
            tx = random.nextInt(14) + 1 + chunkX * 16;
            tz = random.nextInt(14) + 1 + chunkZ * 16;
            if (!this.isBiomeAllowed(world.getBiomeGenForCoords(tx, tz))) continue;
            ty = world.getPrecipitationHeight(tx, tz);
            if (ty < minY || ty > maxY) continue;
            if (!this.suitableSurface(world, tx, ty, tz)) continue;
            this.buildWell(world, tx, ty, tz);
            success = true;
        }
    }

    private boolean isBiomeAllowed(BiomeGenBase biome) {
        return biome != null
                && !this.biomeBlacklist.contains(biome.biomeID)
                && (!this.hasBiomeWhitelist || this.biomeWhitelist.contains(biome.biomeID));
    }

    private static IntSet resolveBiomeIds(String[] entries) {
        IntSet ids = new IntOpenHashSet();
        if (!hasEntries(entries)) {
            return ids;
        }
        BiomeGenBase[] biomes = BiomeGenBase.getBiomeGenArray();
        if (biomes == null) {
            return ids;
        }
        for (BiomeGenBase biome : biomes) {
            if (biome == null) continue;
            for (String entry : entries) {
                if (ConfigResolver.matchesBiomeEntry(biome, entry)) {
                    ids.add(biome.biomeID);
                    break;
                }
            }
        }
        return ids;
    }

    private static boolean hasEntries(String[] entries) {
        if (entries == null) {
            return false;
        }
        for (String entry : entries) {
            if (entry != null && !entry.trim().isEmpty()) {
                return true;
            }
        }
        return false;
    }
}
