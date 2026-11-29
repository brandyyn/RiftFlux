package com.voidsrift.riftflux.amethyst;

import cpw.mods.fml.common.IWorldGenerator;
import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.world.World;
import net.minecraft.world.chunk.IChunkProvider;
import net.minecraftforge.common.util.ForgeDirection;
import com.voidsrift.riftflux.util.ConfigResolver;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * Amethyst geodes, ported from Et Futurum Requiem's 1.17 geode generator. Each geode has one colour, weighted among
 * the colours whose per-colour filters allow the dimension and biome (on top of the global geode filters). Unlike Et
 * Futurum, writes stay inside the 2x2 chunks that exist while this chunk is populated, so a geode never loads or
 * generates neighbouring chunks.
 */
public final class AmethystGeodeGenerator implements IWorldGenerator {
    private static final Logger LOG = LogManager.getLogger("RiftFluxAmethyst");

    private static final int[] DISTRIBUTION_POINTS = {3, 4};
    private static final int[] OUTER_WALL_DISTANCE = {4, 5, 6};
    private static final int[] POINT_OFFSET = {1, 2};
    private static final double FILLING = 1.7D;
    private static final double INNER_LAYER = 2.2D;
    private static final double MIDDLE_LAYER = 3.2D;
    private static final double OUTER_LAYER = 4.2D;
    private static final double CRACK_CHANCE = 0.95D;
    private static final double BASE_CRACK_SIZE = 2.0D;
    private static final int CRACK_POINT_OFFSET = 2;
    private static final double NOISE_MULTIPLIER = 0.05D;
    private static final double BUDDING_CHANCE = 0.083D;
    private static final double BUD_PLACEMENT_CHANCE = 0.35D;
    private static final int SCAN_RADIUS = 16;

    private final int[] colorWeights = new int[AmethystColor.COUNT];
    private final int[] allowedWeights = new int[AmethystColor.COUNT];
    private boolean[][] globalBiomes;
    private boolean[][][] colorBiomes;
    private final Block outerBlock;
    private final int outerMeta;
    private final Block middleBlock;
    private final int middleMeta;

    /** Scratch for one geode; world generation runs on the server thread. */
    private final int[] pointX = new int[4];
    private final int[] pointY = new int[4];
    private final int[] pointZ = new int[4];
    private final int[] pointOffset = new int[4];
    private final int[] crackX = new int[3];
    private final int[] crackY = new int[3];
    private final int[] crackZ = new int[3];
    private int[] buds = new int[192];

    private AmethystGeodeGenerator(Block outer, int outerMeta, Block middle, int middleMeta) {
        this.outerBlock = outer;
        this.outerMeta = outerMeta;
        this.middleBlock = middle;
        this.middleMeta = middleMeta;
    }

    /** Returns the generator, or null (with a log line) when no colour can generate or no shell block resolves. */
    public static AmethystGeodeGenerator create() {
        int[] weights = AmethystConfig.geodeColorWeights.clone();
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        if (total <= 0) {
            LOG.info("Every geode colour has weight 0; RiftFlux geodes are off");
            return null;
        }
        BlockRef outer = resolveBlock(AmethystConfig.geodeOuterBlocks, "GeodeOuterBlocks");
        BlockRef middle = resolveBlock(AmethystConfig.geodeMiddleBlocks, "GeodeMiddleBlocks");
        if (outer == null || middle == null) {
            return null;
        }
        AmethystGeodeGenerator generator = new AmethystGeodeGenerator(outer.block, outer.meta, middle.block, middle.meta);
        System.arraycopy(weights, 0, generator.colorWeights, 0, weights.length);
        return generator;
    }

    private static final class BlockRef {
        final Block block;
        final int meta;

        BlockRef(Block block, int meta) {
            this.block = block;
            this.meta = meta;
        }
    }

    /** First existing modid:block[@meta] entry; init-time only. */
    private static BlockRef resolveBlock(String[] entries, String key) {
        for (String entry : entries) {
            String text = entry.trim();
            int at = text.indexOf('@');
            String id = at < 0 ? text : text.substring(0, at);
            int meta = 0;
            if (at >= 0) {
                try {
                    meta = Integer.parseInt(text.substring(at + 1).trim());
                } catch (NumberFormatException e) {
                    LOG.warn("{}: invalid metadata in '{}'; entry ignored", key, entry);
                    continue;
                }
                if (meta < 0 || meta > 15) {
                    LOG.warn("{}: metadata out of range in '{}'; entry ignored", key, entry);
                    continue;
                }
            }
            int colon = id.indexOf(':');
            if (colon <= 0) {
                LOG.warn("{}: '{}' is not modid:block; entry ignored", key, entry);
                continue;
            }
            Block block = cpw.mods.fml.common.registry.GameRegistry.findBlock(id.substring(0, colon), id.substring(colon + 1));
            if (block != null) {
                return new BlockRef(block, meta);
            }
        }
        LOG.warn("{}: no listed block exists; RiftFlux geodes are off", key);
        return null;
    }

    @Override
    public void generate(Random random, int chunkX, int chunkZ, World world, IChunkProvider chunkGenerator,
            IChunkProvider chunkProvider) {
        int dimension = world.provider.dimensionId;
        if (!allowsDimension(AmethystConfig.geodeFilter, dimension)) {
            return;
        }
        if (AmethystConfig.geodeRarity > 1 && random.nextInt(AmethystConfig.geodeRarity) != 0) {
            return;
        }
        int minX = chunkX << 4;
        int minZ = chunkZ << 4;
        // Geode bodies extend about 4 blocks below and 14 above the origin on each horizontal axis; these origins
        // keep them in the populated 32x32 area.
        int x = minX + 4 + random.nextInt(14);
        int z = minZ + 4 + random.nextInt(14);
        int maxY = Math.max(AmethystConfig.geodeMinY, AmethystConfig.geodeMaxY);
        int y = AmethystConfig.geodeMinY + random.nextInt(maxY - AmethystConfig.geodeMinY + 1);
        ensureBiomeMasks();
        int biome = world.getBiomeGenForCoords(x + 5, z + 5).biomeID;
        if (!allowsBiome(globalBiomes, biome)) {
            return;
        }
        int color = pickColor(random, dimension, biome);
        if (color >= 0) {
            generateGeode(world, random, x, y, z, minX, minZ, color);
        }
    }

    /** Weighted pick among the colours whose own lists allow this dimension and biome, or -1 if none do. */
    private int pickColor(Random random, int dimension, int biome) {
        int total = 0;
        for (int color = 0; color < colorWeights.length; color++) {
            allowedWeights[color] = colorWeights[color] > 0
                    && allowsDimension(AmethystConfig.geodeColorFilters[color], dimension)
                    && allowsBiome(colorBiomes[color], biome) ? colorWeights[color] : 0;
            total += allowedWeights[color];
        }
        if (total <= 0) {
            return -1;
        }
        int roll = random.nextInt(total);
        for (int color = 0; color < allowedWeights.length; color++) {
            roll -= allowedWeights[color];
            if (roll < 0) {
                return color;
            }
        }
        return -1;
    }

    private static boolean allowsDimension(AmethystConfig.Filter filter, int dimension) {
        for (int id : filter.dimensionBlacklist) {
            if (id == dimension) {
                return false;
            }
        }
        if (filter.dimensionWhitelist.length == 0) {
            return true;
        }
        for (int id : filter.dimensionWhitelist) {
            if (id == dimension) {
                return true;
            }
        }
        return false;
    }

    /** masks[0] whitelist, masks[1] blacklist; a null mask means that list is empty. */
    private static boolean allowsBiome(boolean[][] masks, int biome) {
        boolean[] whitelist = masks[0];
        boolean[] blacklist = masks[1];
        if (blacklist != null && biome >= 0 && biome < blacklist.length && blacklist[biome]) {
            return false;
        }
        return whitelist == null || biome >= 0 && biome < whitelist.length && whitelist[biome];
    }

    /** Biome entries resolve after every mod registered its biomes, at the first generated chunk. */
    private void ensureBiomeMasks() {
        if (globalBiomes != null) {
            return;
        }
        boolean[][][] colors = new boolean[AmethystColor.COUNT][][];
        for (int color = 0; color < colors.length; color++) {
            colors[color] = masks(AmethystConfig.geodeColorFilters[color]);
        }
        colorBiomes = colors;
        globalBiomes = masks(AmethystConfig.geodeFilter);
    }

    private static boolean[][] masks(AmethystConfig.Filter filter) {
        return new boolean[][] {ConfigResolver.resolveBiomeMask(filter.biomeWhitelist),
                ConfigResolver.resolveBiomeMask(filter.biomeBlacklist)};
    }

    private void generateGeode(World world, Random random, int x, int y, int z, int areaX, int areaZ, int color) {
        int points = DISTRIBUTION_POINTS[random.nextInt(DISTRIBUTION_POINTS.length)];
        Noise noise = new Noise(random);
        double outerWallMaxDiv = (double) points / OUTER_WALL_DISTANCE[OUTER_WALL_DISTANCE.length - 1];
        double filling = 1.0D / Math.sqrt(FILLING);
        double inner = 1.0D / Math.sqrt(INNER_LAYER + outerWallMaxDiv);
        double middle = 1.0D / Math.sqrt(MIDDLE_LAYER + outerWallMaxDiv);
        double outer = 1.0D / Math.sqrt(OUTER_LAYER + outerWallMaxDiv);
        double crackSize = 1.0D / Math.sqrt(BASE_CRACK_SIZE + random.nextDouble() / 2.0D + (points > 3 ? outerWallMaxDiv : 0.0D));
        boolean crack = random.nextFloat() < CRACK_CHANCE;

        int invalid = 0;
        for (int i = 0; i < points; i++) {
            int px = x + OUTER_WALL_DISTANCE[random.nextInt(OUTER_WALL_DISTANCE.length)];
            int py = y + OUTER_WALL_DISTANCE[random.nextInt(OUTER_WALL_DISTANCE.length)];
            int pz = z + OUTER_WALL_DISTANCE[random.nextInt(OUTER_WALL_DISTANCE.length)];
            Block corner = world.getBlock(px, py, pz);
            if ((corner.getMaterial() != Material.rock || !corner.isOpaqueCube()) && ++invalid > 1) {
                return;
            }
            pointX[i] = px;
            pointY[i] = py;
            pointZ[i] = pz;
            pointOffset[i] = POINT_OFFSET[random.nextInt(POINT_OFFSET.length)];
        }
        if (crack) {
            int s = points * 2 + 1;
            int cx = 0;
            int cz = 0;
            switch (random.nextInt(4)) {
                case 0:
                    cx = s;
                    break;
                case 1:
                    cz = s;
                    break;
                case 2:
                    cx = s;
                    cz = s;
                    break;
                default:
                    break;
            }
            crackX[0] = crackX[1] = crackX[2] = x + cx;
            crackZ[0] = crackZ[1] = crackZ[2] = z + cz;
            crackY[0] = y + 7;
            crackY[1] = y + 5;
            crackY[2] = y + 1;
        }

        Block amethyst = AmethystContent.amethystBlock;
        Block budding = AmethystContent.buddingAmethyst;
        int budCount = 0;
        int x0 = Math.max(x - SCAN_RADIUS, areaX);
        int x1 = Math.min(x + SCAN_RADIUS, areaX + 31);
        int z0 = Math.max(z - SCAN_RADIUS, areaZ);
        int z1 = Math.min(z + SCAN_RADIUS, areaZ + 31);
        int y0 = Math.max(y - SCAN_RADIUS, 1);
        int y1 = Math.min(y + SCAN_RADIUS, world.getHeight() - 1);
        for (int bx = x0; bx <= x1; bx++) {
            for (int by = y0; by <= y1; by++) {
                for (int bz = z0; bz <= z1; bz++) {
                    double n = noise.sample(bx, by, bz) * NOISE_MULTIPLIER;
                    double layer = 0.0D;
                    for (int i = 0; i < points; i++) {
                        layer += inverseSqrt(distanceSq(bx, by, bz, pointX[i], pointY[i], pointZ[i]) + pointOffset[i]) + n;
                    }
                    if (layer < outer) {
                        continue;
                    }
                    Block existing = world.getBlock(bx, by, bz);
                    if (existing.getBlockHardness(world, bx, by, bz) == -1.0F) {
                        continue;
                    }
                    if (layer >= filling) {
                        world.setBlock(bx, by, bz, net.minecraft.init.Blocks.air, 0, 2);
                        continue;
                    }
                    if (crack) {
                        double crackValue = 0.0D;
                        for (int i = 0; i < 3; i++) {
                            crackValue += inverseSqrt(distanceSq(bx, by, bz, crackX[i], crackY[i], crackZ[i]) + CRACK_POINT_OFFSET) + n;
                        }
                        if (crackValue >= crackSize) {
                            world.setBlock(bx, by, bz, net.minecraft.init.Blocks.air, 0, 2);
                            continue;
                        }
                    }
                    if (layer >= inner) {
                        boolean isBudding = random.nextFloat() < BUDDING_CHANCE;
                        world.setBlock(bx, by, bz, isBudding ? budding : amethyst, color, 2);
                        if (isBudding && random.nextFloat() < BUD_PLACEMENT_CHANCE) {
                            if (budCount * 3 + 3 > buds.length) {
                                buds = java.util.Arrays.copyOf(buds, buds.length * 2);
                            }
                            buds[budCount * 3] = bx;
                            buds[budCount * 3 + 1] = by;
                            buds[budCount * 3 + 2] = bz;
                            budCount++;
                        }
                    } else if (layer >= middle) {
                        world.setBlock(bx, by, bz, middleBlock, middleMeta, 2);
                    } else {
                        world.setBlock(bx, by, bz, outerBlock, outerMeta, 2);
                    }
                }
            }
        }

        for (int i = 0; i < budCount; i++) {
            int bx = buds[i * 3];
            int by = buds[i * 3 + 1];
            int bz = buds[i * 3 + 2];
            Block bud = AmethystContent.clusters[random.nextInt(2)][color];
            for (ForgeDirection facing : ForgeDirection.VALID_DIRECTIONS) {
                int tx = bx + facing.offsetX;
                int ty = by + facing.offsetY;
                int tz = bz + facing.offsetZ;
                if (tx < areaX || tx > areaX + 31 || tz < areaZ || tz > areaZ + 31) {
                    continue;
                }
                if (world.isAirBlock(tx, ty, tz)) {
                    world.setBlock(tx, ty, tz, bud, (random.nextBoolean() ? 0 : 6) + facing.ordinal(), 2);
                    break;
                }
            }
        }
    }

    private static double distanceSq(int x, int y, int z, int px, int py, int pz) {
        double dx = x - px;
        double dy = y - py;
        double dz = z - pz;
        return dx * dx + dy * dy + dz * dz;
    }

    /** Et Futurum's fast inverse square root, kept so geode shapes match its layer thresholds. */
    private static double inverseSqrt(double value) {
        double half = 0.5D * value;
        long bits = Double.doubleToRawLongBits(value);
        bits = 6910469410427058090L - (bits >> 1);
        double result = Double.longBitsToDouble(bits);
        return result * (1.5D - half * result * result);
    }

    /** Single-octave 3D Perlin noise at 1/16 frequency, standing in for Et Futurum's double Perlin sampler. */
    private static final class Noise {
        private final int[] perm = new int[512];
        private final double offsetX;
        private final double offsetY;
        private final double offsetZ;

        Noise(Random random) {
            offsetX = random.nextDouble() * 256.0D;
            offsetY = random.nextDouble() * 256.0D;
            offsetZ = random.nextDouble() * 256.0D;
            for (int i = 0; i < 256; i++) {
                perm[i] = i;
            }
            for (int i = 0; i < 256; i++) {
                int j = random.nextInt(256 - i) + i;
                int swap = perm[i];
                perm[i] = perm[j];
                perm[j] = swap;
                perm[i + 256] = perm[i];
            }
        }

        double sample(int x, int y, int z) {
            double fx = x / 16.0D + offsetX;
            double fy = y / 16.0D + offsetY;
            double fz = z / 16.0D + offsetZ;
            int ix = (int) Math.floor(fx);
            int iy = (int) Math.floor(fy);
            int iz = (int) Math.floor(fz);
            fx -= ix;
            fy -= iy;
            fz -= iz;
            ix &= 255;
            iy &= 255;
            iz &= 255;
            double u = fade(fx);
            double v = fade(fy);
            double w = fade(fz);
            int a = perm[ix] + iy;
            int aa = perm[a] + iz;
            int ab = perm[a + 1] + iz;
            int b = perm[ix + 1] + iy;
            int ba = perm[b] + iz;
            int bb = perm[b + 1] + iz;
            return lerp(w,
                    lerp(v, lerp(u, grad(perm[aa], fx, fy, fz), grad(perm[ba], fx - 1, fy, fz)),
                            lerp(u, grad(perm[ab], fx, fy - 1, fz), grad(perm[bb], fx - 1, fy - 1, fz))),
                    lerp(v, lerp(u, grad(perm[aa + 1], fx, fy, fz - 1), grad(perm[ba + 1], fx - 1, fy, fz - 1)),
                            lerp(u, grad(perm[ab + 1], fx, fy - 1, fz - 1), grad(perm[bb + 1], fx - 1, fy - 1, fz - 1))));
        }

        private static double fade(double t) {
            return t * t * t * (t * (t * 6 - 15) + 10);
        }

        private static double lerp(double t, double a, double b) {
            return a + t * (b - a);
        }

        private static double grad(int hash, double x, double y, double z) {
            int h = hash & 15;
            double u = h < 8 ? x : y;
            double v = h < 4 ? y : h == 12 || h == 14 ? x : z;
            return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
        }
    }
}
