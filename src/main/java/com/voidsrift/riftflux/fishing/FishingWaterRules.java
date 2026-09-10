package com.voidsrift.riftflux.fishing;

import cpw.mods.fml.common.FMLLog;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.util.ArrayList;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.init.Blocks;
import net.minecraft.world.World;

/** Resolves configured fishable blocks once, keeping world scans allocation-free. */
public final class FishingWaterRules {
    private static Block[] blocks = new Block[0];
    private static int[] metadata = new int[0];

    private FishingWaterRules() {
    }

    public static void configure(String[] definitions) {
        ArrayList<Block> resolvedBlocks = new ArrayList<Block>();
        IntArrayList resolvedMetadata = new IntArrayList();
        if (definitions != null) {
            for (String definition : definitions) {
                if (definition == null) {
                    continue;
                }
                String value = definition.trim();
                if (value.isEmpty()) {
                    continue;
                }

                int requestedMetadata = -1;
                int metadataSeparator = value.lastIndexOf('@');
                if (metadataSeparator > 0 && metadataSeparator < value.length() - 1) {
                    try {
                        requestedMetadata = Integer.parseInt(value.substring(metadataSeparator + 1).trim());
                        value = value.substring(0, metadataSeparator).trim();
                    } catch (NumberFormatException ignored) {
                        FMLLog.warning("[RiftFlux] Ignoring invalid fishing water metadata: %s", definition);
                        continue;
                    }
                }

                Object resolved = Block.blockRegistry.getObject(value);
                if (!(resolved instanceof Block)) {
                    FMLLog.warning("[RiftFlux] Fishing water block not found: %s", value);
                    continue;
                }
                resolvedBlocks.add((Block) resolved);
                resolvedMetadata.add(requestedMetadata);
            }
        }

        if (resolvedBlocks.isEmpty()) {
            FMLLog.warning("[RiftFlux] No valid fishing water blocks configured; restoring vanilla water entries.");
            resolvedBlocks.add(Blocks.water);
            resolvedMetadata.add(-1);
            resolvedBlocks.add(Blocks.flowing_water);
            resolvedMetadata.add(-1);
        }
        blocks = resolvedBlocks.toArray(new Block[resolvedBlocks.size()]);
        metadata = resolvedMetadata.toIntArray();
    }

    public static boolean isFishable(World world, int x, int y, int z) {
        if (world == null) {
            return false;
        }
        Block block = world.getBlock(x, y, z);
        int blockMetadata = world.getBlockMetadata(x, y, z);
        for (int index = 0; index < blocks.length; index++) {
            if (blocks[index] == block && (metadata[index] < 0 || metadata[index] == blockMetadata)) {
                return true;
            }
        }
        return false;
    }

    public static double surfaceY(World world, int x, int y, int z) {
        if (world == null) {
            return y + 1.0D;
        }
        Block block = world.getBlock(x, y, z);
        if (block instanceof BlockLiquid) {
            return y + 1.0D - BlockLiquid.getLiquidHeightPercent(world.getBlockMetadata(x, y, z));
        }
        return y + 1.0D;
    }
}
