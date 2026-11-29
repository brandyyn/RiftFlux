package com.voidsrift.riftflux.enchanting;

import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Blocks;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.storage.ExtendedBlockStorage;

/**
 * Enchanting power summed over an area around a table (enchanting power config). A table container sets
 * {@link #activePower} for the duration of its server-side level calculation; the EnchantmentHelper mixin reads it.
 */
public final class AreaEnchantPower {
    public static final float NOT_SCANNED = -1.0F;
    private static final int INACTIVE = -1;

    /** Power for the level calculation running on the server thread, or INACTIVE outside one. */
    private static int activePower = INACTIVE;

    private AreaEnchantPower() {
    }

    /**
     * Called at the start of a table container's slot-change handler. Returns the container's cached power, scanning
     * only when an enchantable item is present and nothing was scanned yet.
     */
    public static float begin(World world, int x, int y, int z, ItemStack stack, float cached) {
        if (world.isRemote || stack == null || !stack.isItemEnchantable()) {
            return cached;
        }
        float power = cached < 0.0F ? scan(world, x, y, z) : cached;
        activePower = (int) power;
        return power;
    }

    public static void end() {
        activePower = INACTIVE;
    }

    public static int adjust(int vanillaPower) {
        return activePower == INACTIVE ? vanillaPower : activePower;
    }

    /** Walks loaded chunk sections directly, skipping empty sections and air before any block method call. */
    static float scan(World world, int x, int y, int z) {
        int radius = EnchantingPowerConfig.horizontalRadius;
        int vertical = EnchantingPowerConfig.verticalRadius;
        boolean spherical = EnchantingPowerConfig.spherical;
        EnchantPowerRules.ensureResolved();
        // With a negative entry a later block can lower the total, so only stop early without one.
        float cap = EnchantPowerRules.anyNegative() ? Float.POSITIVE_INFINITY : EnchantingPowerConfig.maxPower;
        Block lastBlock = null;
        float[] lastPowers = null;
        float radiusSq = (radius + 0.5F) * (radius + 0.5F);
        float verticalSq = (vertical + 0.5F) * (vertical + 0.5F);
        int minY = Math.max(0, y - vertical);
        int maxY = Math.min(255, y + vertical);
        float power = 0.0F;
        for (int cx = (x - radius) >> 4; cx <= (x + radius) >> 4; cx++) {
            for (int cz = (z - radius) >> 4; cz <= (z + radius) >> 4; cz++) {
                if (!world.getChunkProvider().chunkExists(cx, cz)) {
                    continue;
                }
                Chunk chunk = world.getChunkFromChunkCoords(cx, cz);
                ExtendedBlockStorage[] sections = chunk.getBlockStorageArray();
                int x0 = Math.max(x - radius, cx << 4);
                int x1 = Math.min(x + radius, (cx << 4) + 15);
                int z0 = Math.max(z - radius, cz << 4);
                int z1 = Math.min(z + radius, (cz << 4) + 15);
                for (int sy = minY >> 4; sy <= maxY >> 4; sy++) {
                    ExtendedBlockStorage section = sections[sy];
                    if (section == null || section.isEmpty()) {
                        continue;
                    }
                    int y0 = Math.max(minY, sy << 4);
                    int y1 = Math.min(maxY, (sy << 4) + 15);
                    for (int by = y0; by <= y1; by++) {
                        int dy = by - y;
                        float yPart = verticalSq == 0.0F ? 0.0F : dy * dy / verticalSq;
                        for (int bz = z0; bz <= z1; bz++) {
                            int rowX0 = x0;
                            int rowX1 = x1;
                            if (spherical) {
                                // Solve the ellipsoid once per row for its x span instead of testing every block.
                                int dz = bz - z;
                                float remaining = 1.0F - yPart - dz * dz / radiusSq;
                                if (remaining < 0.0F) {
                                    continue;
                                }
                                int reach = (int) Math.sqrt(remaining * radiusSq);
                                rowX0 = Math.max(x0, x - reach);
                                rowX1 = Math.min(x1, x + reach);
                            }
                            for (int bx = rowX0; bx <= rowX1; bx++) {
                                Block block = section.getBlockByExtId(bx & 15, by & 15, bz & 15);
                                // Identity check first: plain air is the common case and needs no virtual call.
                                if (block == Blocks.air || block.getMaterial() == Material.air) {
                                    continue;
                                }
                                // Runs of the same block (walls of shelves) reuse the previous rule lookup.
                                if (block != lastBlock) {
                                    lastBlock = block;
                                    lastPowers = EnchantPowerRules.powersOf(block);
                                }
                                float configured = lastPowers == null ? Float.NaN
                                        : lastPowers[section.getExtBlockMetadata(bx & 15, by & 15, bz & 15)];
                                if (configured == configured) {
                                    power += configured;
                                } else {
                                    // Bookshelves are the common case; skip the virtual call for them.
                                    power += block == Blocks.bookshelf ? 1.0F : block.getEnchantPowerBonus(world, bx, by, bz);
                                }
                                // calcItemStackEnchantability clamps to MaxPower, so further blocks cannot change the result.
                                if (power >= cap) {
                                    return power;
                                }
                            }
                        }
                    }
                }
            }
        }
        return power;
    }
}
